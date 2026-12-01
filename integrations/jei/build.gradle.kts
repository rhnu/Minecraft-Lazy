import rhx.lazy.buildlogic.IntegrationDataGen
import rhx.lazy.buildlogic.IntegrationOwner
import rhx.lazy.buildlogic.IntegrationSide

plugins {
    id("lazy.integration")
}

lazyIntegration {
    id.set("jei")
    owner.set(IntegrationOwner.JEI)
    side.set(IntegrationSide.CLIENT)
    requiredMod("jei", "jei_version_range")
    dataGen.set(IntegrationDataGen.CONTRIBUTION)
}

dependencies {
    compileOnly(libs.jei)
    add("integrationRuntime", libs.jei)
}
