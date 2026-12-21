plugins {
    id("space.kscience.gradle.mpp")
//    application
}

kscience {
    useCoroutines()
    jvm()
    js{
        binaries.executable()
        browser{
            commonWebpackConfig{
                cssSupport{
                    enabled = true
                }
                scssSupport{
                    enabled = true
                }
            }
        }
    }
    dependencies {
        implementation(projects.visionforgeSolid)
        implementation(projects.visionforgeHep)
    }

    jsMain {
        implementation(projects.visionforgeThreejs)
    }
}

kotlin.explicitApi = null

//application {
//    mainClass.set("space.kscience.visionforge.solid.demo.FXDemoAppKt")
//}