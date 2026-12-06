package io.github.hammer1900.build

import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.InputSource

/**
 * The pure half of the merged-manifest gate.
 *
 * It reads the merged manifest and the two backup rule files as text, so the rules can be
 * exercised with fixtures on the JVM. The Gradle task only supplies the paths and fails.
 */
object ManifestChecker {
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    private const val INTERNET = "android.permission.INTERNET"

    data class Result(val errors: List<String>) {
        val ok: Boolean get() = errors.isEmpty()
    }

    fun check(
        manifestXml: String,
        backupRulesXml: String?,
        dataExtractionRulesXml: String?,
    ): Result {
        val errors = mutableListOf<String>()
        val manifest = parse(manifestXml, "merged manifest", errors) ?: return Result(errors)

        for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
            val nodes = manifest.getElementsByTagName(tag)
            for (i in 0 until nodes.length) {
                val name = (nodes.item(i) as Element).getAttributeNS(ANDROID_NS, "name")
                if (name == INTERNET) {
                    errors += "The merged manifest requests INTERNET in <$tag>."
                }
            }
        }

        val application = manifest.getElementsByTagName("application")
            .item(0) as? Element
        when {
            application == null -> errors += "The merged manifest has no <application>."
            !application.hasAttributeNS(ANDROID_NS, "allowBackup") ||
                application.getAttributeNS(ANDROID_NS, "allowBackup") != "false" ->
                errors += "The merged manifest must set android:allowBackup=\"false\"."
        }

        errors += checkRuleFile("backup_rules.xml", backupRulesXml)
        errors += checkRuleFile("data_extraction_rules.xml", dataExtractionRulesXml)
        return Result(errors)
    }

    private fun checkRuleFile(name: String, xml: String?): List<String> {
        if (xml == null) return listOf("$name is missing.")
        val errors = mutableListOf<String>()
        val root = parse(xml, name, errors) ?: return errors
        val excludes = root.getElementsByTagName("exclude")
        val domains = (0 until excludes.length)
            .map { (excludes.item(it) as Element).getAttribute("domain") }
            .toSet()
        for (domain in listOf("root", "file")) {
            if (domain !in domains) {
                errors += "$name must exclude the $domain domain."
            }
        }
        return errors
    }

    private fun parse(xml: String, label: String, errors: MutableList<String>): Element? {
        return try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
            factory.newDocumentBuilder()
                .parse(InputSource(StringReader(xml)))
                .documentElement
        } catch (e: Exception) {
            errors += "$label is not valid XML: ${e.message}"
            null
        }
    }
}
