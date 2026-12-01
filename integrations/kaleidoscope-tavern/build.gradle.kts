plugins { id("lazy.integration") }

lazyIntegration {
    id.set("kaleidoscope_tavern")
    requiredMod("kaleidoscope_tavern", "kaleidoscope_tavern_version_range")
}

dependencies {
    add("integrationRuntime", libs.kaleidoscope.tavern)
}
