import rhx.lazy.buildlogic.IntegrationDataGen

plugins {
    id("lazy.integration")
}

lazyIntegration {
    id.set("curios")
    requiredMod("curios", "curios_version_range")
    dataGen.set(IntegrationDataGen.PARTNER)
}

dependencies {
    compileOnly(libs.curios.api)
    add("integrationRuntime", libs.curios.runtime)
}
