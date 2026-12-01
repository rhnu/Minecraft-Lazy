plugins { id("lazy.integration") }

lazyIntegration {
    id.set("kaleidoscope_end")
    requiredMod("kaleidoscope_end", "kaleidoscope_end_version_range")
}

dependencies {
    add("integrationRuntime", libs.kaleidoscope.end)
    add("integrationRuntime", libs.kaleidoscope.cookery)
    add("integrationRuntime", libs.kaleidoscope.lib)
}
