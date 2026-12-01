plugins { id("lazy.integration") }

lazyIntegration {
    id.set("eternal_starlight_delight")
    requiredMod("eternal_starlight_delight", "eternal_starlight_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.eternal.starlight.delight)
    add("integrationRuntime", libs.farmers.delight)
    add("integrationRuntime", libs.eternal.starlight)
}
