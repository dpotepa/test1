/**
 * Cisza project settings.
 * Plugin versions live here, so a plugin is downloaded only by a module that applies it.
 * The Android `app` module is included only when an Android SDK is present,
 * so the pure Kotlin `core` module and its tests run on any machine with a JDK.
 */
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("com.android.application") version "8.7.3"
        id("org.jetbrains.kotlin.android") version "2.0.21"
        id("org.jetbrains.kotlin.jvm") version "2.0.21"
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "cisza"
include(":core")

val hasAndroidSdk = System.getenv("ANDROID_HOME") != null || file("local.properties").exists()
if (hasAndroidSdk) include(":app")
