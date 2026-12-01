plugins { id("lazy.integration") }

lazyIntegration {
    id.set("avaritia_delight")
    requiredMod("avaritia_delight", "avaritia_delight_version_range")
}

dependencies {
    add("integrationRuntime", libs.avaritias.delight)
    add("integrationRuntime", libs.farmers.delight)
    add("integrationRuntime", libs.re.avaritia)
}
