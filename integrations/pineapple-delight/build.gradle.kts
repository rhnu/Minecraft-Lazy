plugins { id("lazy.integration") }

lazyIntegration {
    id.set("pineapple_delight")
    requiredMod("pineapple_delight", "pineapple_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.pineapple.delight)
    add("integrationRuntime", libs.farmers.delight)
}
