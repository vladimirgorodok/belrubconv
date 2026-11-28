pluginManagement {
    repositories {
        maven {
            name = "Google Maven"
            url = uri("https://dl.google.com/dl/android/maven2/")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "BelRubConv"
include(":app")