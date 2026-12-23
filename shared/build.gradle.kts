import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.room)
    alias(libs.plugins.ksp)
}

group = "com.seiko.tv.anime"
version = "1.0-SNAPSHOT"

kotlin {
    jvm {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilations.all {
            compilerOptions.configure {
                jvmTarget.set(JvmTarget.JVM_11)
            }
        }
    }

    android {
        namespace = "com.seiko.tv.anime.shared"
        compileSdk = 37
        minSdk = 24
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    iosArm64 {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        all {
            languageSettings {
                optIn("androidx.compose.material3.ExperimentalMaterial3Api")
                optIn("org.jetbrains.compose.resources.ExperimentalResourceApi")
            }
        }

        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(compose.ui)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.animationGraphics)
            implementation(compose.materialIconsExtended)
            implementation(compose.material3)
            implementation(compose.components.resources)
            implementation(compose.uiUtil)
            implementation(compose.preview)

            implementation(libs.jetbrains.androidx.navigation.compose)
            implementation(libs.jetbrains.androidx.lifecycle.viewmodel)
            implementation(libs.jetbrains.androidx.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.androidx.lifecycle.runtime.compose)

            implementation(libs.coil)
            implementation(libs.coil.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.compose.viewmodel.navigation)

            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)

            implementation(libs.ksoup)
            implementation(libs.kermit)
            implementation(libs.kotlinx.atomicfu)

            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.room.paging)
            implementation(libs.sqlite.bundled)
            implementation(libs.androidx.paging.common)
            implementation(libs.chaintech.media.player)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.ktor.client.cio)
            implementation(libs.koin.android)
            implementation(libs.media3.exoplayer)
            implementation(libs.media3.exoplayer.hls)
            implementation(libs.media3.ui)
        }

        jvmMain.dependencies {
            api(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.cio)

            // Desktop player: user's JavaCvPlayer FFmpeg engine via JitPack.
            implementation(libs.javacv.player.core)
            implementation(libs.javacv.player.ui.compose)
            implementation(libs.javacv.player.video.skia)
            implementation(libs.media3.common.lite)
            // JavaCV trimmed to FFmpeg only: drop OpenCV and other bytedeco
            // modules that javacv-platform would otherwise pull in.
            implementation("org.bytedeco:javacv-platform:${libs.versions.bytedeco.javacv.get()}") {
                exclude(group = "org.bytedeco", module = "opencv-platform")
                exclude(group = "org.bytedeco", module = "opencv")
                exclude(group = "org.bytedeco", module = "artoolkitplus")
                exclude(group = "org.bytedeco", module = "flycapture")
                exclude(group = "org.bytedeco", module = "libdc1394")
                exclude(group = "org.bytedeco", module = "libfreenect")
                exclude(group = "org.bytedeco", module = "libfreenect2")
                exclude(group = "org.bytedeco", module = "librealsense")
                exclude(group = "org.bytedeco", module = "librealsense2")
                exclude(group = "org.bytedeco", module = "videoinput")
                exclude(group = "org.bytedeco", module = "tesseract")
                exclude(group = "org.bytedeco", module = "leptonica")
                exclude(group = "org.bytedeco", module = "openblas")
            }
            implementation(libs.bytedeco.ffmpeg.platform.gpl)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.seiko.tv.anime"
    generateResClass = always
}

room {
    schemaDirectory("$projectDir/schemas")
    generateKotlin = true
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspJvm", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}
