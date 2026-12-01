plugins { id("lazy.integration") }

lazyIntegration {
    id.set("kaleidoscope_nether")
    requiredMod("kaleidoscope_nether", "kaleidoscope_nether_version_range")
}

dependencies {
    add("integrationRuntime", libs.kaleidoscope.nether)
    add("integrationRuntime", libs.kaleidoscope.cookery)
}
