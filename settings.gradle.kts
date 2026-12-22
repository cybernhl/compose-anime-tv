enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // FreeReflection / Hson (to be removed in later steps) and the
        // Desktop player libraries are published via JitPack.
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "compose-anime-tv"

include(
    ":androidApp",
    ":shared",
    ":feature:service",
)
