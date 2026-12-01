plugins { id("lazy.integration") }

lazyIntegration {
    id.set("crabbersdelight")
    requiredMod("crabbersdelight", "crabbers_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.crabbers.delight)
    add("integrationRuntime", libs.farmers.delight)
}
