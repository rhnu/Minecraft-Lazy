plugins { id("lazy.integration") }

lazyIntegration {
    id.set("fruitsdelight")
    requiredMod("fruitsdelight", "fruits_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.fruits.delight)
    add("integrationRuntime", libs.farmers.delight)
}
