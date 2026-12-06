package io.github.hammer1900.build

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestCheckerTest {
    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader.getResource("$name.xml")) { "missing fixture $name" }
            .readText()

    private fun check(manifest: String, rules: Boolean = true): ManifestChecker.Result =
        ManifestChecker.check(
            manifestXml = manifest,
            backupRulesXml = if (rules) fixture("backup_rules") else null,
            dataExtractionRulesXml = if (rules) fixture("data_extraction_rules") else null,
        )

    @Test
    fun `clean manifest passes`() {
        val result = check(fixture("manifest_clean"))
        assertTrue(result.errors.joinToString(), result.ok)
    }

    @Test
    fun `INTERNET in uses-permission fails`() {
        val result = check(fixture("manifest_internet"))
        assertFalse(result.ok)
        assertTrue(result.errors.any { it.contains("INTERNET") })
    }

    @Test
    fun `INTERNET in uses-permission-sdk-23 fails`() {
        val result = check(fixture("manifest_internet_sdk23"))
        assertFalse(result.ok)
        assertTrue(result.errors.any { it.contains("uses-permission-sdk-23") })
    }

    @Test
    fun `missing allowBackup fails`() {
        val result = check(fixture("manifest_missing_allow_backup"))
        assertFalse(result.ok)
        assertTrue(result.errors.any { it.contains("allowBackup") })
    }

    @Test
    fun `allowBackup true fails`() {
        val result = check(fixture("manifest_allow_backup_true"))
        assertFalse(result.ok)
        assertTrue(result.errors.any { it.contains("allowBackup") })
    }

    @Test
    fun `missing rule files fail`() {
        val result = check(fixture("manifest_clean"), rules = false)
        assertFalse(result.ok)
        assertEquals(2, result.errors.count { it.contains("is missing") })
    }

    @Test
    fun `rule file without the file domain fails`() {
        val manifest = fixture("manifest_clean")
        val result = ManifestChecker.check(
            manifestXml = manifest,
            backupRulesXml = fixture("backup_rules_missing_file_domain"),
            dataExtractionRulesXml = fixture("data_extraction_rules"),
        )
        assertFalse(result.ok)
        assertTrue(result.errors.any { it.contains("backup_rules.xml") })
    }
}
