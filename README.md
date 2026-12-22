# compose-anime-tv

Compose Multiplatform 動畫 app（原 Android TV 專案逐步改寫中，見
`dcos/cmp_kmp_migration_plan.md`）。

## 架構

JetBrains 現行 CMP 結構，只要 Android / iOS / Desktop：

- `shared`：KMP 共享模組（UI、ViewModel、導航、focuskit、播放器抽象、
  Sakura 資料層、Ksoup parser、Room KMP、Koin DI）。
  - Android 播放器：Media3 ExoPlayer
  - Desktop 播放器：JavaCvPlayer（FFmpeg + Skia，JavaCV 裁剪至 FFmpeg）
  - iOS 播放器：stub，待 AVPlayer 整合
- `androidApp`：Android 薄入口（Activity/Application）
- `iosApp`：iOS 薄入口（SwiftUI + ComposeUIViewController）
- `desktopApp`：Desktop 薄入口（Compose Desktop Window）

## 版本

Kotlin 2.4.20、Compose Multiplatform 1.13.0、Gradle 9.4.1、AGP 9.1.1、
compileSdk 37、minSdk 24。版本統一由 `gradle/libs.versions.toml` 控制。

## 驗證

GitHub Actions：Android（parser jvmTest + assembleDebug）、Desktop compile、
iOS（simulator 編譯 + unsigned IPA artifact；正式簽名需 development team）。
