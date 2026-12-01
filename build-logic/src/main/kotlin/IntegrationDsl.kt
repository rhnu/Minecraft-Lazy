package rhx.lazy.buildlogic

import org.gradle.api.Project
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import javax.inject.Inject

public enum class IntegrationOwner {
    LAZY,
    JADE,
    JEI,
    KUBEJS,
}

public enum class IntegrationSide {
    BOTH,
    CLIENT,
}

public enum class IntegrationDataGen {
    NONE,
    CONTRIBUTION,
    PARTNER,
    COMMON,
}

public data class IntegrationModRequirement(
    val id: String,
    val versionRef: String,
    val side: IntegrationSide? = null,
) {
    internal fun toRecord(): String = "$id|$versionRef"

    public fun metadataSide(integrationSide: IntegrationSide): IntegrationSide =
        if (integrationSide == IntegrationSide.CLIENT) IntegrationSide.CLIENT else side ?: integrationSide
}

public data class IntegrationDescriptor(
    val id: String,
    val owner: IntegrationOwner,
    val side: IntegrationSide,
    val requiredMods: List<IntegrationModRequirement>,
    val optionalMods: List<IntegrationModRequirement>,
    val dependencies: List<String>,
    val mixinConfigs: List<String>,
    val dataGen: IntegrationDataGen,
) {
    public fun toCatalogRecord(): String {
        val bridgePackage = id.replace('-', '_').replace('.', '_')
        val bridgeName = id.split('-', '_', '.').joinToString("") { part -> part.replaceFirstChar(Char::uppercaseChar) }
        return listOf(
            id,
            owner.name,
            side.name,
            requiredMods.joinToString(",", transform = IntegrationModRequirement::toRecord),
            dependencies.joinToString(","),
            (dataGen != IntegrationDataGen.NONE).toString(),
            "rhx.lazy.generated.integration.$bridgePackage.${bridgeName}IntegrationBridge",
        ).joinToString("~")
    }
}

public data class IntegrationProject(
    val project: Project,
    val descriptor: IntegrationDescriptor,
)

public fun Project.loadIntegrationProjects(): Map<String, IntegrationProject> {
    val integrations = project(":integrations").subprojects.sortedBy { it.path }.map { integration ->
        evaluationDependsOn(integration.path)
        IntegrationProject(integration, integration.extensions.getByType(LazyIntegrationExtension::class.java).descriptor())
    }
    return integrations.groupBy { it.descriptor.id }.mapValues { (id, projects) ->
        require(projects.size == 1) { "Duplicate Lazy integration '$id': ${projects.map { it.project.path }}" }
        projects.single()
    }
}

public fun Map<String, IntegrationProject>.integrationClosure(requested: Collection<String>): Set<String> =
    buildSet {
        val pending = ArrayDeque(requested.sorted())
        while (pending.isNotEmpty()) {
            val id = pending.removeFirst()
            val integration = requireNotNull(this@integrationClosure[id]) {
                "Unknown Lazy integration '$id'; expected one of ${this@integrationClosure.keys.sorted()}"
            }
            if (add(id)) integration.descriptor.dependencies.sorted().forEach(pending::addLast)
        }
    }

public abstract class LazyIntegrationExtension @Inject constructor(
    objects: ObjectFactory,
) {
    public val id: Property<String> = objects.property(String::class.java)
    public val owner: Property<IntegrationOwner> = objects.property(IntegrationOwner::class.java).convention(IntegrationOwner.LAZY)
    public val side: Property<IntegrationSide> = objects.property(IntegrationSide::class.java).convention(IntegrationSide.BOTH)
    public val requiredMods: ListProperty<IntegrationModRequirement> =
        objects.listProperty(IntegrationModRequirement::class.java).convention(emptyList())
    public val optionalMods: ListProperty<IntegrationModRequirement> =
        objects.listProperty(IntegrationModRequirement::class.java).convention(emptyList())
    public val integrationDependencies: ListProperty<String> = objects.listProperty(String::class.java).convention(emptyList())
    public val mixinConfigs: ListProperty<String> = objects.listProperty(String::class.java).convention(emptyList())
    public val dataGen: Property<IntegrationDataGen> =
        objects.property(IntegrationDataGen::class.java).convention(IntegrationDataGen.NONE)

    public fun requiredMod(
        id: String,
        versionRef: String,
    ) {
        requiredMods.add(IntegrationModRequirement(id, versionRef))
    }

    public fun optionalMod(
        id: String,
        versionRef: String,
        side: IntegrationSide? = null,
    ) {
        optionalMods.add(IntegrationModRequirement(id, versionRef, side))
    }

    public fun dependsOn(id: String) {
        integrationDependencies.add(id)
    }

    public fun mixinConfig(path: String) {
        mixinConfigs.add(path)
    }

    internal fun descriptor(): IntegrationDescriptor =
        IntegrationDescriptor(
            id.get(),
            owner.get(),
            side.get(),
            requiredMods.get(),
            optionalMods.get(),
            integrationDependencies.get(),
            mixinConfigs.get(),
            dataGen.get(),
        )
}
