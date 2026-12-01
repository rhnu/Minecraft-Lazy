plugins { id("lazy.integration") }

lazyIntegration {
    id.set("farmersdelight")
    requiredMod("farmersdelight", "farmers_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.farmers.delight)
}
