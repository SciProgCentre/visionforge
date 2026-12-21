plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    alias(spclibs.plugins.kotlin.jupyter.api)
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
//    id("com.gradleup.shadow") version "8.3.6"
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.kotlin.link")
}

kotlin {
    jvmToolchain(25)
    js {
        useEsModules()
        browser {
            commonWebpackConfig {
                outputFileName = "js/visionforge-playground.js"
                cssSupport {
                    enabled = true
                }
                scssSupport {
                    enabled = true
                }
            }
        }
        binaries.executable()
    }

    jvm {
//        withJava()
        compilerOptions {
            freeCompilerArgs.addAll("-Xjvm-default=all")

        }
        testRuns["test"].executionTask.configure {
            useJUnitPlatform()
        }
    }

    sourceSets {
        getByName("commonMain") {
            dependencies {
                implementation(projects.visionforgeSolid)
                implementation(projects.plotlyKt.plotlyKtCore)
                implementation(projects.visionforgeMarkdown)
                implementation(projects.visionforgeTables)
                implementation(projects.visionforgeHep)
                api(projects.visionforgeJupyter.visionforgeJupyterCommon)
            }
        }

       getByName("jsMain") {
            dependencies {
                implementation(projects.visionforgeThreejs)
//                compileOnly(npm("webpack-bundle-analyzer","4.5.0"))
            }
        }

        getByName("jvmMain"){
            dependencies {
                implementation("io.ktor:ktor-server-cio")
                implementation(projects.visionforgeServer)

                implementation(projects.visionforgeLwjgl)
                implementation(compose.desktop.currentOs)
                implementation(project.dependencies.platform("org.lwjgl:lwjgl-bom:3.4.2"))
                implementation("org.lwjglx:lwjgl3-awt:0.2.5")
                implementation("org.lwjgl:lwjgl-opengl")

                implementation(spclibs.logback.classic)
            }
        }

        all {
            languageSettings.optIn("space.kscience.dataforge.misc.DFExperimental")
        }
    }
}

val debug = false

val jsBrowserDistribution = if(debug) {
    tasks.getByName("jsBrowserDevelopmentExecutableDistribution")
} else {
    tasks.getByName("jsBrowserDistribution")
}

tasks.getByName<ProcessResources>("jvmProcessResources") {
    dependsOn(jsBrowserDistribution)
    from(jsBrowserDistribution)
}

kotlinJupyter {
    integrations {
        producer("space.kscience.visionforge.examples.VisionForgePlayGroundForJupyter")
    }
}

tasks.findByName("shadowJar")?.dependsOn("processJupyterApiResources")

//application{
//    mainClass.set("space.kscience.visionforge.examples.ShapesKt")
//}