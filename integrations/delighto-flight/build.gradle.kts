plugins { id("lazy.integration") }

lazyIntegration {
    id.set("delighto_flight")
    requiredMod("delighto_flight", "delighto_flight_version_range")
}

dependencies {
    add("integrationRuntime", libs.delight.o.flight)
    add("integrationRuntime", libs.farmers.delight)
}
