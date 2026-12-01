plugins { id("lazy.integration") }

lazyIntegration {
    id.set("vintagedelight")
    requiredMod("vintagedelight", "vintage_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.vintage.delight.kots)
    add("integrationRuntime", libs.farmers.delight)
}
