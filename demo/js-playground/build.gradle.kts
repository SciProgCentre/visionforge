plugins {
    id("space.kscience.gradle.mpp")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
}

kotlin {
    explicitApi = null
}

kscience {
    useCoroutines()
    js {
        browser {
            binaries.executable()
            commonWebpackConfig {
                cssSupport {
                    enabled = true
                }
                scssSupport {
                    enabled = true
                }
                sourceMaps = true
            }
        }
    }

    dependencies {
        implementation(projects.plotlyKt.plotlyKtCore)
        implementation(projects.visionforge.visionforgeHep)
        implementation(projects.visionforge.visionforgeMarkdown)
        implementation(projects.visionforge.visionforgeThreejs)
    }
}