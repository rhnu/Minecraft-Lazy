plugins { id("lazy.integration") }

lazyIntegration {
    id.set("kaleidoscope_grilling")
    requiredMod("kaleidoscope_grilling", "kaleidoscope_grilling_version_range")
}

dependencies {
    add("integrationRuntime", libs.kaleidoscope.grilling)
    add("integrationRuntime", libs.kaleidoscope.cookery)
}
