plugins {
    id("space.kscience.gradle.mpp")
    `maven-publish`
}


kscience {
    jvm()
    js {
        binaries.library()
    }
    dependencies {
        api(projects.visionforgeCore)
        api(libs.kotmark)
        api(libs.kotmark.kotlinxHtml)

    }
    useSerialization()
}