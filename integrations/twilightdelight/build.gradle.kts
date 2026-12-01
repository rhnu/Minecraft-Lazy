plugins { id("lazy.integration") }

lazyIntegration {
    id.set("twilightdelight")
    requiredMod("twilightdelight", "twilight_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.twilight.delight)
    add("integrationRuntime", libs.farmers.delight)
    add("integrationRuntime", libs.twilight.forest)
}
