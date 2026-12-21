plugins {
    id("space.kscience.gradle.jvm")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
    `maven-publish`
}

dependencies {
    api(projects.visionforgeSolid)
    api(projects.visionforgeComposeMultiplatform)

    api(platform("org.lwjgl:lwjgl-bom:3.4.2"))
    api("org.lwjglx:lwjgl3-awt:0.2.5")
    api("org.lwjgl:lwjgl-opengl")
    runtimeOnly("org.lwjgl:lwjgl::natives-windows")
    runtimeOnly("org.lwjgl:lwjgl-opengl::natives-windows")
    runtimeOnly("org.lwjgl:lwjgl::natives-linux")
    runtimeOnly("org.lwjgl:lwjgl-opengl::natives-linux")
}

kscience{
    maturity = space.kscience.gradle.Maturity.PROTOTYPE
}