package io.github.hammer1900.build

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.GradleException
import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.DefaultTask
import org.gradle.kotlin.dsl.register

/**
 * Fails the build when the *merged* manifest gains INTERNET or loses the backup exclusions.
 *
 * The source manifest is not enough: libraries contribute permissions during manifest merging.
 * The task is wired to `check` and to each variant's `assemble` task, never to `preBuild`,
 * which would create a cycle through `processManifest`.
 */
class ManifestGatePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val components = project.extensions
            .getByType(ApplicationAndroidComponentsExtension::class.java)

        components.onVariants { variant ->
            val suffix = variant.name.replaceFirstChar { it.uppercaseChar() }
            val backupRules = project.layout.projectDirectory.file("src/main/res/xml/backup_rules.xml")
            val dataExtractionRules = project.layout.projectDirectory
                .file("src/main/res/xml/data_extraction_rules.xml")

            val gate = project.tasks.create(
                "checkMergedManifest$suffix",
                CheckMergedManifestTask::class.java,
            )
            gate.group = "verification"
            gate.description =
                "Fails if the $suffix merged manifest requests INTERNET or allows backup."
            gate.mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
            gate.backupRules.set(backupRules)
            gate.dataExtractionRules.set(dataExtractionRules)
            gate.trackedRuleFiles.from(backupRules, dataExtractionRules)

            project.tasks.matching {
                it.name == "check" || it.name == "assemble$suffix"
            }.configureEach {
                dependsOn(gate)
            }
        }
    }
}

abstract class CheckMergedManifestTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Internal
    abstract val backupRules: RegularFileProperty

    @get:Internal
    abstract val dataExtractionRules: RegularFileProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val trackedRuleFiles: ConfigurableFileCollection

    @TaskAction
    fun check() {
        val result = ManifestChecker.check(
            manifestXml = mergedManifest.get().asFile.readText(),
            backupRulesXml = backupRules.get().asFile.takeIf { it.isFile }?.readText(),
            dataExtractionRulesXml = dataExtractionRules.get().asFile.takeIf { it.isFile }?.readText(),
        )
        if (!result.ok) {
            throw GradleException(
                "Merged-manifest gate failed:\n" + result.errors.joinToString("\n") { " - $it" },
            )
        }
    }
}
