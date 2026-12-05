package io.github.hammer1900.stumpery.record

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

sealed interface LogLoad {
    data class Loaded(val events: List<Event>) : LogLoad

    /** A line was written by a newer build. Nothing is replayed and every append is refused. */
    data class ReadOnly(val schemaVersion: Int) : LogLoad

    data class Corrupt(val lineNumber: Int, val message: String) : LogLoad
}

/**
 * The one file: `filesDir/events.jsonl`.
 *
 * Every save writes a temp file in the same directory, flushes it, forces it to disk and renames
 * it atomically. There is no copy fallback: a filesystem that cannot move atomically fails loudly.
 * The rename is the durability boundary; v1 does not fsync the directory.
 */
class EventLogFile(
    private val file: File,
    private val codec: EventCodec = EventCodec(),
    private val openOutput: (File) -> OutputStream = { FileOutputStream(it) },
    private val moveFile: (Path, Path) -> Unit = { source, target ->
        Files.move(
            source,
            target,
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING,
        )
    },
) {
    fun load(): LogLoad {
        if (!file.isFile) return LogLoad.Loaded(emptyList())
        return try {
            decode(file.readText(Charsets.UTF_8))
        } catch (e: IOException) {
            LogLoad.Corrupt(0, e.message ?: "cannot read the log")
        }
    }

    private fun decode(text: String): LogLoad = when (val parsed = codec.decodeLog(text)) {
        is ParsedLog.Ok -> LogLoad.Loaded(parsed.events)
        is ParsedLog.Future -> LogLoad.ReadOnly(parsed.version)
        is ParsedLog.Malformed -> LogLoad.Corrupt(parsed.lineNumber, parsed.message)
    }

    /**
     * Rewrites the whole log. The old file is untouched until the rename succeeds; on any failure
     * the temp file is removed.
     */
    fun save(events: List<Event>) {
        val target = file.absoluteFile
        val directory = target.parentFile
            ?: throw IOException("The log has no parent directory: $target")
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Cannot create the log directory: $directory")
        }

        val bytes = codec.encodeAll(events).toByteArray(Charsets.UTF_8)
        val temp = File.createTempFile(".${target.name}.", ".tmp", directory)
        var moved = false
        try {
            openOutput(temp).use { output ->
                output.write(bytes)
                output.flush()
                if (output is FileOutputStream) {
                    output.channel.force(true)
                }
            }
            moveFile(temp.toPath(), target.toPath())
            moved = true
        } finally {
            if (!moved) {
                temp.delete()
            }
        }
    }

    /** Copies the file as it is on disk. This is the export path, including a read-only future log. */
    fun copyTo(output: OutputStream) {
        if (!file.isFile) return
        file.inputStream().use { input -> input.copyTo(output) }
    }

    /** Deletes everything without appending an event. It works on a read-only future log. */
    fun deleteAll() {
        save(emptyList())
    }
}
