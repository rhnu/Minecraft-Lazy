plugins { id("lazy.integration") }

lazyIntegration {
    id.set("kaleidoscope_cookery")
    requiredMod("kaleidoscope_cookery", "kaleidoscope_cookery_version_range")
}

dependencies {
    add("integrationRuntime", libs.kaleidoscope.cookery)
}
