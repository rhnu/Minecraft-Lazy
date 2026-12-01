import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.api.attributes.Attribute
import org.gradle.jvm.tasks.Jar
import org.slf4j.event.Level
import rhx.lazy.buildlogic.IntegrationSide
import rhx.lazy.buildlogic.ValidateIntegrationManifest
import rhx.lazy.buildlogic.integrationClosure
import rhx.lazy.buildlogic.loadIntegrationProjects

plugins {
    id("lazy.mod")
    idea
}

val modId = providers.gradleProperty("mod_id").get()
val coreProjects = listOf(project(":integration-api"), project(":runtime"))
coreProjects.forEach { evaluationDependsOn(it.path) }
val integrations = loadIntegrationProjects()
val bundledProjects = coreProjects + integrations.values.map { it.project }

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("mod_group_id").get()

base { archivesName.set(modId) }

sourceSets.main {
    resources {
        srcDir("src/generated/resources")
        exclude("**/*.bbmodel", "**/.gitkeep", "**/.cache/**")
    }
}

val localRuntime by configurations.creating
val clientIntegrationsRuntime by configurations.creating
val serverIntegrationsRuntime by configurations.creating
val bundledModules by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}
val bundledModuleDirectories =
    bundledModules.incoming.artifactView {
        attributes.attribute(Attribute.of("artifactType", String::class.java), "lazy-bundled-directory")
    }.files

val clientIntegrationsRun by sourceSets.creating { runtimeClasspath += sourceSets.main.get().output }
val serverIntegrationsRun by sourceSets.creating { runtimeClasspath += sourceSets.main.get().output }

configurations.named(clientIntegrationsRun.implementationConfigurationName) {
    extendsFrom(configurations.implementation.get())
}
configurations.named(clientIntegrationsRun.runtimeOnlyConfigurationName) {
    extendsFrom(configurations.runtimeOnly.get(), localRuntime, clientIntegrationsRuntime)
}
configurations.named(serverIntegrationsRun.implementationConfigurationName) {
    extendsFrom(configurations.implementation.get())
}
configurations.named(serverIntegrationsRun.runtimeOnlyConfigurationName) {
    extendsFrom(configurations.runtimeOnly.get(), localRuntime, serverIntegrationsRuntime)
}
configurations.runtimeClasspath { extendsFrom(localRuntime) }

val integrationCatalogSpec =
    integrations.values.joinToString("\n") { it.descriptor.toCatalogRecord() }

data class IntegrationMixinRecord(
    val integrationId: String,
    val config: String,
    val requiredModIds: List<String>,
)

val integrationMixinRecords =
    integrations.values.flatMap { (_, descriptor) ->
        val requiredModIds = descriptor.requiredMods.map { it.id }.distinct().sorted()
        descriptor.mixinConfigs.map { config -> IntegrationMixinRecord(descriptor.id, config, requiredModIds) }
    }

val duplicateMixinConfigs = integrationMixinRecords.groupBy(IntegrationMixinRecord::config).filterValues { it.size > 1 }
require(duplicateMixinConfigs.isEmpty()) {
    "Mixin configs must be owned by exactly one integration: " +
        duplicateMixinConfigs.mapValues { (_, records) -> records.map(IntegrationMixinRecord::integrationId) }
}

data class IntegrationMetadataRecord(
    val integrationId: String,
    val side: IntegrationSide,
    val modId: String,
    val versionProperty: String,
)

val integrationMetadataRecords =
    integrations.values.flatMap { (_, descriptor) ->
        (descriptor.requiredMods + descriptor.optionalMods).map { mod ->
            IntegrationMetadataRecord(descriptor.id, mod.metadataSide(descriptor.side), mod.id, mod.versionRef)
        }
    }

extensions.configure<KspExtension> {
    arg("lazy.integration.catalog", integrationCatalogSpec)
}

neoForge {
    addModdingDependenciesTo(clientIntegrationsRun)
    addModdingDependenciesTo(serverIntegrationsRun)

    runs {
        create("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("server") {
            server()
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("clientIntegrations") {
            client()
            sourceSet = clientIntegrationsRun
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("serverIntegrations") {
            server()
            sourceSet = serverIntegrationsRun
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("gameTestServer") {
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.DEBUG
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
            bundledProjects.forEach { bundledProject -> sourceSet(bundledProject.sourceSets.main.get()) }
        }
    }

    unitTest {
        testedMod = mods[modId]
    }
}

val knownIntegrations = integrations.keys
val requestedIntegrationProperty = providers.gradleProperty("lazy.integrations").orNull
val requestedIntegrations =
    requestedIntegrationProperty?.split(',')?.map(String::trim)?.filter(String::isNotEmpty)?.toSet() ?: knownIntegrations
val selectedIntegrations = integrations.integrationClosure(requestedIntegrations)
val runsServerIntegrations = gradle.startParameter.taskNames.any { taskName -> taskName.endsWith("runServerIntegrations") }
if (requestedIntegrationProperty != null && runsServerIntegrations) {
    val clientOnlySelections = selectedIntegrations.filter { integrations.getValue(it).descriptor.side == IntegrationSide.CLIENT }
    require(clientOnlySelections.isEmpty()) {
        "Client-only Lazy integrations cannot be selected for runServerIntegrations: ${clientOnlySelections.sorted()}"
    }
}

dependencies {
    compileOnly(project(":codegen:integration-annotations"))
    ksp(project(":codegen:integration-processor"))
    bundledProjects.forEach { bundledProject ->
        implementation(bundledProject)
        bundledModules(bundledProject)
    }
    localRuntime(libs.guideme.api)
    testRuntimeOnly(libs.guideme.api)
    selectedIntegrations.sorted().forEach { integrationId ->
        val (integrationProject, descriptor) = integrations.getValue(integrationId)
        val runtimeDependency =
            project(
                mapOf(
                    "path" to integrationProject.path,
                    "configuration" to "integrationRuntimeElements",
                ),
            )
        clientIntegrationsRuntime(runtimeDependency)
        if (descriptor.side != IntegrationSide.CLIENT) {
            serverIntegrationsRuntime(runtimeDependency)
        }
    }
}

val generateModMetadata by tasks.registering(ProcessResources::class) {
    val replacements =
        providers.provider {
            val baseProperties =
                listOf(
                    "minecraft_version_range",
                    "neo_version_range",
                    "loader_version_range",
                    "mod_id",
                    "mod_name",
                    "mod_license",
                    "mod_version",
                    "mod_authors",
                    "mod_description",
                    "ldlib2_version_range",
                    "guideme_version_range",
                ).associateWith { key -> providers.gradleProperty(key).get() }
            val integrationMixins =
                integrationMixinRecords.joinToString("\n\n") { record ->
                    val requiredMods = record.requiredModIds.joinToString(", ") { modId -> "\"$modId\"" }
                    """
                    [[mixins]]
                    config="${record.config}"
                    requiredMods=[$requiredMods]
                    """.trimIndent()
                }
            val integrationDependencies =
                integrationMetadataRecords
                    .groupBy(IntegrationMetadataRecord::modId)
                    .toSortedMap()
                    .map { (dependencyModId, declarations) ->
                        val versionProperties = declarations.map(IntegrationMetadataRecord::versionProperty).distinct()
                        require(versionProperties.size == 1) {
                            "Conflicting version properties for '$dependencyModId': $versionProperties"
                        }
                        val side = if (declarations.all { it.side == IntegrationSide.CLIENT }) IntegrationSide.CLIENT else IntegrationSide.BOTH
                        val owners = declarations.map(IntegrationMetadataRecord::integrationId).distinct().sorted()
                        """
                        [[dependencies.$modId]]
                        modId="$dependencyModId"
                        type="optional"
                        versionRange="${providers.gradleProperty(versionProperties.single()).get()}"
                        ordering="AFTER"
                        side="$side"
                        reason="Enables Lazy integration(s): ${owners.joinToString(", ")}"
                        """.trimIndent()
                    }.joinToString("\n\n")
            baseProperties +
                mapOf(
                    "integration_mixins" to integrationMixins,
                    "integration_dependencies" to integrationDependencies,
                )
        }
    inputs.properties(replacements.get())
    doFirst { expand(replacements.get()) }
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}

sourceSets.main { resources.srcDir(generateModMetadata) }
neoForge.ideSyncTask(generateModMetadata)

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    includeEmptyDirs = false
    from(bundledModuleDirectories)
}

tasks.named<Jar>("sourcesJar") {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    includeEmptyDirs = false
    bundledProjects.forEach { bundledProject ->
        from(bundledProject.extensions.getByType<JavaPluginExtension>().sourceSets.getByName("main").allSource)
    }
}

val validateIntegrationManifest by tasks.registering(ValidateIntegrationManifest::class) {
    group = "verification"
    description = "Verify the generated KSP integration manifest matches the Gradle DSL descriptors."
    dependsOn("kspKotlin")
    manifestFile.set(layout.buildDirectory.file("generated/ksp/main/resources/META-INF/lazy/integrations.json"))
    expectedRecords.set(integrationCatalogSpec.lineSequence().filter(String::isNotBlank).toList())
}

tasks.named("check") {
    dependsOn(validateIntegrationManifest)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = modId
            artifact(tasks.named("jar"))
            artifact(tasks.named("sourcesJar"))
        }
    }
    repositories {
        maven {
            name = "projectLocal"
            url = uri(rootProject.layout.projectDirectory.dir("repo"))
        }
    }
}

idea.module {
    isDownloadSources = true
    isDownloadJavadoc = true
}
