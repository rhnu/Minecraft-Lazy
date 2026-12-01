import rhx.lazy.buildlogic.IntegrationDataGen
import rhx.lazy.buildlogic.IntegrationSide

plugins {
    id("lazy.integration")
}

lazyIntegration {
    id.set("mekanism")
    requiredMod("mekanism", "mekanism_version_range")
    optionalMod("jei", "jei_version_range", IntegrationSide.CLIENT)
    dataGen.set(IntegrationDataGen.CONTRIBUTION)
}

dependencies {
    compileOnly(libs.mekanism)
    compileOnly(libs.jei)
    testImplementation(libs.mekanism)
    add("integrationRuntime", libs.mekanism)
}
