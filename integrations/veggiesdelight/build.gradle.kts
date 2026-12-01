plugins { id("lazy.integration") }

lazyIntegration {
    id.set("veggiesdelight")
    requiredMod("veggiesdelight", "veggies_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.veggies.delight)
    add("integrationRuntime", libs.farmers.delight)
}
