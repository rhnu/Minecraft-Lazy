plugins { id("lazy.integration") }

lazyIntegration {
    id.set("ubesdelight")
    requiredMod("ubesdelight", "ubes_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.ubes.delight)
    add("integrationRuntime", libs.farmers.delight)
}
