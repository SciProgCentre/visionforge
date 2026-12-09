plugins {
    id("space.kscience.gradle.mpp")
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