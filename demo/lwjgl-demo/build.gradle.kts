plugins {
    id("space.kscience.gradle.jvm")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
}

dependencies {
    implementation(projects.visionforgeLwjgl)
    implementation(compose.desktop.currentOs)
    implementation(platform("org.lwjgl:lwjgl-bom:3.4.2"))
    implementation("org.lwjglx:lwjgl3-awt:0.2.5")
    implementation("org.lwjgl:lwjgl-opengl")
    testImplementation(kotlin("test"))
}

compose {
    desktop {
        application {
            mainClass = "space.kscience.visionforge.lwjgl.demo.SurfaceSmokeAppKt"
        }
    }
}