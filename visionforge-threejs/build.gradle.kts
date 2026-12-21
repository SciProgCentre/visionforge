plugins {
    id("space.kscience.gradle.mpp")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
    `maven-publish`
}

kotlin {
    explicitApi = org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode.Disabled
}

kscience {
    js{
        browser {
            commonWebpackConfig{
                cssSupport{
                    enabled = true
                }
                scssSupport{
                    enabled = true
                }
                sourceMaps = true
            }
        }
    }

    commonMain {
        api(projects.visionforgeSolid)
    }

    jsMain {
        api(projects.visionforgeComposeHtml)
        api(kotlinWrappers.js)
        api("io.github.vinceglb:filekit-core:0.17.1")
        npm("three", "0.187.0")
        npm("@types/three", "0.187.0")
        npm("three-csg-ts", "3.2.0")
        npm("makio-meshline", "1.4.0")
    }
}


