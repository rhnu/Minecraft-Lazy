plugins { id("lazy.integration") }

lazyIntegration {
    id.set("mooncake_delight")
    requiredMod("mooncake_delight", "mooncake_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.mooncake.delight)
    add("integrationRuntime", libs.farmers.delight)
}
