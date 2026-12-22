import org.jetbrains.compose.compose
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
//    alias(libs.plugins.kotlin.multiplatform)
//    kotlin("multiplatform")
    kotlin("jvm")
    id("org.jetbrains.compose")
//    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
//  alias(libs.plugins.jetbrains.compose.hot.reload)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
//  jvm() {
//    compilations.all {
//      kotlinOptions.jvmTarget = Versions.Java.jvmTarget
//    }
//    withJava()
//  }
    jvmToolchain(17)
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
    sourceSets {
//    val desktopMain by getting {
//      dependencies {
//        implementation(projects.core)
//        implementation(compose.desktop.currentOs)
//      }
//    }

        val main by getting {
            dependencies {
                implementation(projects.core)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.koin.core)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.seiko.tv.anime.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "AnimeTV"
            packageVersion = "1.0.0"
            modules("java.sql") // https://github.com/JetBrains/compose-jb/issues/381
            modules("jdk.unsupported")
            modules("jdk.unsupported.desktop")
            macOS {
                bundleID = Package.applicationId
//        iconFile.set(project.file("src/desktopMain/resources/icon/ic_launcher.icns"))
            }
            linux {
//        iconFile.set(project.file("src/desktopMain/resources/icon/ic_launcher.png"))
            }
            windows {
                shortcut = true
                menu = true
//        iconFile.set(project.file("src/desktopMain/resources/icon/ic_launcher.ico"))
            }
        }
    }
}
