plugins { id("lazy.integration") }

lazyIntegration {
    id.set("rusticdelight")
    requiredMod("rusticdelight", "rustic_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.rustic.delight)
    add("integrationRuntime", libs.farmers.delight)
}
