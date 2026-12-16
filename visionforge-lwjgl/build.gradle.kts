plugins {
    id("space.kscience.gradle.jvm")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
    `maven-publish`
}

dependencies {
    api(projects.visionforgeSolid)
    implementation(projects.visionforgeComposeMultiplatform)
    implementation(compose.desktop.currentOs)
    testImplementation(kotlin("test"))

    implementation(platform("org.lwjgl:lwjgl-bom:3.4.2"))
    implementation("org.lwjglx:lwjgl3-awt:0.2.5")
    implementation("org.lwjgl:lwjgl-opengl")
    runtimeOnly("org.lwjgl:lwjgl::natives-windows")
    runtimeOnly("org.lwjgl:lwjgl-opengl::natives-windows")
    runtimeOnly("org.lwjgl:lwjgl::natives-linux")
    runtimeOnly("org.lwjgl:lwjgl-opengl::natives-linux")
}

compose {
    desktop {
        application {
            mainClass = "space.kscience.visionforge.lwjgl.demo.SurfaceSmokeAppKt"
        }
    }
}

kscience{
    maturity = space.kscience.gradle.Maturity.PROTOTYPE
}