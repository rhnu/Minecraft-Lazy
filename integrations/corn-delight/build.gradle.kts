plugins { id("lazy.integration") }

lazyIntegration {
    id.set("corn_delight")
    requiredMod("corn_delight", "corn_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.corn.delight)
    add("integrationRuntime", libs.farmers.delight)
    add("integrationRuntime", libs.mysterious.mountain.lib)
}
