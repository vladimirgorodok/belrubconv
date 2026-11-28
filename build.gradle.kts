plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

pluginManagement {
    repositories {
        mavenCentral()
        maven {
            name = "Gradle Plugin"
            url = uri("https://plugins.gradle.org/m2/")
        }
        maven {
            name = "Local Plugin Repo"
            url = uri("file:///root/gradle-plugin-m2")
        }
    }
}