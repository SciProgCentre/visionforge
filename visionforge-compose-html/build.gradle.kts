plugins {
    id("space.kscience.gradle.mpp")
    alias(spclibs.plugins.compose.compiler)
    alias(spclibs.plugins.compose.jb)
    `maven-publish`
}

kscience {
    js()
//    jvm()

    commonMain{
        api(projects.visionforgeCore)
        api(libs.compose.runtime)
    }
    jsMain{
        api(libs.bootstrap.compose)
        api(libs.bootstrap.compose.icons)
        api(libs.compose.html.core)
    }
}