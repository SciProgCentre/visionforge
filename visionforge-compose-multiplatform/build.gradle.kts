import space.kscience.gradle.Maturity

plugins {
    id("space.kscience.gradle.mpp")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
    `maven-publish`
}

kscience {
    jvm()
//    wasm()
}

kotlin {
//    android()
    sourceSets {
        commonMain {
            dependencies {
                api(projects.visionforgeCore)
                api(libs.compose.foundation)
                api(libs.compose.runtime)
                api(libs.compose.material)
                api(libs.compose.materialIconsExtended)
            }
        }
        jvmMain {
            dependencies {
                implementation(libs.compose.colorpicker)
                implementation(libs.compose.splitpane)
            }
        }
    }
}

readme {
    maturity = Maturity.EXPERIMENTAL
}