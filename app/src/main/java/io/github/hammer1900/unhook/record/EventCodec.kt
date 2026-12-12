package io.github.hammer1900.unhook.record

import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class LogParseException(message: String) : Exception(message)

sealed interface DecodedLine {
    data class Known(val event: Event) : DecodedLine

    data class Future(val version: Int) : DecodedLine
}

sealed interface ParsedLog {
    data class Ok(val events: List<Event>) : ParsedLog

    data class Future(val version: Int) : ParsedLog

    data class Malformed(val lineNumber: Int, val message: String) : ParsedLog
}

/**
 * The JSONL codec. One event per line; the envelope is read first, then the payload by kind.
 * There are no polymorphic sealed classes, so an unknown kind is preserved instead of throwing.
 *
 * v1 is migrated in memory: a known v1 event becomes a v2 event (a split vessel gets the
 * "Vessel" habit name; a together vessel keeps its single tank name). Unknown v1 kinds keep
 * their raw line and their v1 byte for byte. The file is only rewritten on the next save.
 */
class EventCodec {
    fun encode(event: Event): String {
        if (event.data == null) {
            return event.rawLine ?: fail("An event of kind '${event.kind}' has no payload.")
        }
        val line = buildJsonObject {
            put("v", SCHEMA_VERSION)
            put("id", event.id)
            put("kind", event.kind)
            put("vesselId", event.vesselId)
            put("localDate", event.localDate.toString())
            put("seq", event.seq)
            put("ts", event.ts)
            put("data", encodeData(event.data))
        }
        return line.toString()
    }

    fun encodeAll(events: List<Event>): String = buildString {
        for (event in events) {
            append(encode(event))
            append('\n')
        }
    }

    fun decodeLine(line: String): DecodedLine {
        val obj = parseObject(line)
        val version = obj.requiredInt("v")
        if (version > SCHEMA_VERSION) return DecodedLine.Future(version)
        if (version < 1) fail("unsupported schema v$version")

        val kind = obj.requiredString("kind")
        val data = if (kind in EventKinds.known) {
            val dataObject = obj["data"] as? JsonObject ?: fail("'$kind' has no data object")
            decodeData(kind, dataObject, version)
        } else {
            null
        }

        return DecodedLine.Known(
            Event(
                v = if (data != null) SCHEMA_VERSION else version,
                id = obj.requiredString("id"),
                kind = kind,
                vesselId = obj.requiredString("vesselId"),
                localDate = obj.requiredDate("localDate"),
                seq = obj.requiredLong("seq"),
                ts = obj.requiredLong("ts"),
                data = data,
                rawLine = if (data == null) line else null,
            ),
        )
    }

    /**
     * Reads a whole file. A BOM is stripped, CRLF and blank lines are accepted, and an incomplete
     * final line is discarded. A malformed line that is not the tail fails with its 1-based number.
     */
    fun decodeLog(text: String): ParsedLog {
        val normalized = text.removePrefix("\uFEFF")
        val endsWithNewline = normalized.endsWith('\n')
        val lines = normalized.split('\n')
        val lastIndex = lines.lastIndex
        val events = mutableListOf<Event>()
        var failure: ParsedLog? = null

        val meaningful = lines.withIndex().filter { it.value.removeSuffix("\r").isNotBlank() }
        for ((index, raw) in meaningful) {
            val isTail = index == lastIndex && !endsWithNewline
            when (val result = decodeOne(raw.removeSuffix("\r"), index + 1, isTail)) {
                is LineResult.Known -> events += result.event
                is LineResult.Failure -> {
                    failure = result.failure
                    break
                }
                LineResult.Skip -> Unit
            }
        }
        return failure ?: ParsedLog.Ok(events)
    }

    private fun decodeOne(line: String, lineNumber: Int, isTail: Boolean): LineResult = try {
        when (val decoded = decodeLine(line)) {
            is DecodedLine.Future -> LineResult.Failure(ParsedLog.Future(decoded.version))
            is DecodedLine.Known -> LineResult.Known(decoded.event)
        }
    } catch (e: LogParseException) {
        if (isTail) {
            LineResult.Skip
        } else {
            LineResult.Failure(ParsedLog.Malformed(lineNumber, e.message ?: "malformed line"))
        }
    }

    private sealed interface LineResult {
        data class Known(val event: Event) : LineResult

        data class Failure(val failure: ParsedLog) : LineResult

        data object Skip : LineResult
    }

    private fun parseObject(line: String): JsonObject {
        val element = try {
            Json.parseToJsonElement(line)
        } catch (e: SerializationException) {
            fail("not valid JSON: ${e.message}")
        }
        return element as? JsonObject ?: fail("not a JSON object")
    }

    private fun decodeData(kind: String, data: JsonObject, version: Int): EventData =
        when (kind) {
            EventKinds.SETUP -> {
                val modeName = data.requiredString("mode")
                val mode = Mode.entries.firstOrNull { it.name == modeName }
                    ?: fail("unknown mode '$modeName'")
                val tanks = data["tanks"] as? JsonArray ?: fail("'setup' has no tanks array")
                val defs = tanks.map { element ->
                    val tank = element as? JsonObject ?: fail("a tank is not an object")
                    TankDef(tank.requiredInt("id"), tank.optionalString("name"))
                }
                val name = if (version >= 2) {
                    data.requiredString("name")
                } else {
                    migratedHabitName(mode, defs)
                }
                EventData.Setup(mode, name, defs)
            }
            EventKinds.SLIP -> EventData.Slip(data.requiredInt("tankId"))
            EventKinds.SLIP_UNDONE -> EventData.SlipUndone(data.requiredString("slipId"))
            EventKinds.TANK_RENAMED -> EventData.TankRenamed(
                tankId = data.requiredInt("tankId"),
                name = data.requiredString("name"),
            )
            EventKinds.HABIT_RENAMED -> EventData.HabitRenamed(name = data.requiredString("name"))
            else -> fail("unknown kind '$kind'")
        }

    private fun migratedHabitName(mode: Mode, tanks: List<TankDef>): String =
        if (mode == Mode.TOGETHER) {
            tanks.singleOrNull()?.name?.trim()?.takeIf { it.isNotEmpty() } ?: FALLBACK_HABIT_NAME
        } else {
            FALLBACK_HABIT_NAME
        }

    private fun encodeData(data: EventData): JsonObject = when (data) {
        is EventData.Setup -> buildJsonObject {
            put("mode", data.mode.name)
            put("name", data.name ?: fail("A setup event has no habit name."))
            put(
                "tanks",
                buildJsonArray {
                    for (tank in data.tanks) {
                        add(
                            buildJsonObject {
                                put("id", tank.id)
                                tank.name?.let { put("name", it) }
                            },
                        )
                    }
                },
            )
        }
        is EventData.Slip -> buildJsonObject { put("tankId", data.tankId) }
        is EventData.SlipUndone -> buildJsonObject { put("slipId", data.slipId) }
        is EventData.TankRenamed -> buildJsonObject {
            put("tankId", data.tankId)
            put("name", data.name)
        }
        is EventData.HabitRenamed -> buildJsonObject { put("name", data.name) }
    }

    private fun fail(message: String): Nothing = throw LogParseException(message)
}

private fun JsonObject.requiredString(name: String): String {
    val primitive = this[name] as? JsonPrimitive ?: fail("missing string '$name'")
    if (!primitive.isString) fail("'$name' is not a string")
    if (primitive.content.isBlank()) fail("'$name' is blank")
    return primitive.content
}

private fun JsonObject.optionalString(name: String): String? {
    val element = this[name] ?: return null
    val primitive = element as? JsonPrimitive ?: fail("'$name' is not a string")
    if (!primitive.isString) fail("'$name' is not a string")
    return primitive.content
}

private fun JsonObject.requiredInt(name: String): Int {
    val primitive = this[name] as? JsonPrimitive ?: fail("missing integer '$name'")
    return primitive.content.toIntOrNull() ?: fail("'$name' is not an integer")
}

private fun JsonObject.requiredLong(name: String): Long {
    val primitive = this[name] as? JsonPrimitive ?: fail("missing integer '$name'")
    return primitive.content.toLongOrNull() ?: fail("'$name' is not an integer")
}

private fun JsonObject.requiredDate(name: String): LocalDate {
    val value = requiredString(name)
    return try {
        LocalDate.parse(value)
    } catch (e: DateTimeParseException) {
        fail("'$name' is not an ISO date: $value")
    }
}

private fun fail(message: String): Nothing = throw LogParseException(message)
