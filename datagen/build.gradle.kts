import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.language.jvm.tasks.ProcessResources
import org.slf4j.event.Level
import rhx.lazy.buildlogic.IntegrationDataGen
import rhx.lazy.buildlogic.IntegrationOwner
import rhx.lazy.buildlogic.IntegrationSide
import rhx.lazy.buildlogic.integrationClosure
import rhx.lazy.buildlogic.loadIntegrationProjects

plugins {
    id("lazy.datagen")
}

description = "Development-only data generators for Lazy and its integrations."

val modId = providers.gradleProperty("mod_id").get()
val integrationApiProject = project(":integration-api")
val runtimeProject = project(":runtime")
val modProject = project(":mod")

listOf(integrationApiProject, runtimeProject, modProject).forEach { dataGenProject ->
    evaluationDependsOn(dataGenProject.path)
}

val integrations = loadIntegrationProjects()
val contributionIds = integrations.filterValues { it.descriptor.dataGen != IntegrationDataGen.NONE }.keys
val commonIds = integrations.filterValues { it.descriptor.dataGen == IntegrationDataGen.COMMON }.keys
val partnerIds = integrations.filterValues { it.descriptor.dataGen == IntegrationDataGen.PARTNER }.keys
val dataGenProjects = integrations.integrationClosure(commonIds + partnerIds).map(integrations::getValue)
val bootstrapDescriptors = integrations.integrationClosure(commonIds).map { integrations.getValue(it).descriptor }
dataGenProjects.forEach { (_, descriptor) ->
    require(descriptor.side == IntegrationSide.BOTH) { "DataGen cannot load client-only integration '${descriptor.id}'" }
}
bootstrapDescriptors.forEach { descriptor ->
    require(descriptor.owner == IntegrationOwner.LAZY) { "DataGen cannot bootstrap framework integration '${descriptor.id}'" }
}

val generateModMetadata = modProject.tasks.named<ProcessResources>("generateModMetadata")
sourceSets.main {
    resources.srcDir(generateModMetadata)
    resources.srcDir(modProject.layout.projectDirectory.dir("src/main/resources"))
}

extensions.configure<KspExtension> {
    arg("lazy.datagen.integrations", (contributionIds + "runtime").sorted().joinToString(","))
    arg("lazy.datagen.bootstrap", bootstrapDescriptors.joinToString("\n") { it.toCatalogRecord() })
}

dependencies {
    implementation(runtimeProject)
    dataGenProjects.forEach { (integrationProject, _) ->
        implementation(integrationProject)
        implementation(project(mapOf("path" to integrationProject.path, "configuration" to "integrationRequiredRuntimeElements")))
    }
    compileOnly(project(":codegen:integration-annotations"))
    ksp(project(":codegen:integration-processor"))
    runtimeOnly(libs.guideme.api)
}

neoForge {
    runs {
        create("data") {
            data()
            programArguments.addAll(
                "--mod",
                modId,
                "--all",
                "--output",
                modProject.layout.projectDirectory.dir("src/generated/resources").asFile.absolutePath,
                "--existing",
                modProject.layout.projectDirectory.dir("src/main/resources").asFile.absolutePath,
            )
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.INFO
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
            sourceSet(integrationApiProject.sourceSets.main.get())
            sourceSet(runtimeProject.sourceSets.main.get())
            dataGenProjects.forEach { (integrationProject, _) -> sourceSet(integrationProject.sourceSets.main.get()) }
        }
    }
}
