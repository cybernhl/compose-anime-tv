# Compose Multiplatform (CMP) + Kotlin Multiplatform (KMP) 遷移規劃書

本文件為 **compose-anime-tv** 專案從純 Android 應用逐步遷移至 **CMP (Compose Multiplatform) + KMP (Kotlin Multiplatform)** 全平台（Android + iOS + Desktop JVM）架構的完整技術規劃與實施步驟。

---

## 一、 現狀分析與遷移目標

### 1. 專案現況 (Current Architecture)
- **:app** (Android Application)
  - 包含大部分 Compose UI 畫面 (`HomeScene`, `DetailScene`, `TagScene`, `FeedScene`, `FavoriteScene`, `PlayerScene`)。
  - 包含 ViewModel、Jetpack Navigation 路由機制、TV D-Pad 焦點控制 (`focuskit`)、播放器 (`ExoPlayer`)。
- **:core** (KMP Library Module)
  - 已具備基本的 `commonMain`, `androidMain`, `jvmMain` 設定。
- **:feature:service** (KMP Library Module)
  - 負責網路請求 (Ktor/OkHttp)、HTML 解析 (Ksoup/Jsoup)、本地資料庫 (Room) 與 AnimeRepository。
- **:desktop** (JVM Desktop Module)
  - Desktop 端入口模組。
- **:iosApp** (Xcode Project)
  - iOS 端入口模組。

### 2. 遷移目標 (Migration Goals)
1. **共享最大化 (Maximum Code Sharing)**：
   - 將所有 UI 畫面、ViewModel、導航路由、DI (Koin)、資料庫 (Room KMP)、網路服務 (Ktor) 全部遷移至 **`commonMain`**。
2. **多平台支援 (Multiplatform Targets)**：
   - **Android** (Phone & TV / Android TV D-Pad 支援)
   - **Desktop** (Windows / macOS / Linux JVM)
   - **iOS** (iOS 15+ via Compose Multiplatform for iOS)
3. **平台差異化處理 (Expect/Actual Abstraction)**：
   - **影片播放器 (Video Player)**：Android (ExoPlayer) / Desktop (VLCj 或 Multiplatform Player) / iOS (AVPlayer)。
   - **全螢幕與系統欄/方向控制**：Android SystemBar / Desktop Window control / iOS SafeArea。

---

## 二、 全局架構藍圖 (Target Architecture Diagram)

```mermaid
graph TD
    subgraph Platform Launchers [平台啟動層]
        AndroidApp[":app (Android Runner)"]
        DesktopApp[":desktop (JVM Runner)"]
        IOSApp[":iosApp (Xcode Runner)"]
    end

    subgraph Common UI Layer [CMP 共享 UI 層 - :core]
        AppUI["commonMain App()"]
        Navigation["Multiplatform Navigation"]
        Screens["Home / Detail / Tag / Feed / Favorite"]
        ViewModels["KMP ViewModels (Lifecycle-aware)"]
        FocusKit["Compose Multiplatform Focus System"]
        CoilImage["Coil 3.x KMP Image Loading"]
    end

    subgraph Service Layer [KMP 資料與服務層 - :feature:service]
        Repository["AnimeRepository"]
        Network["Ktor Client + Ksoup HTML Parser"]
        Database["Room Multiplatform (SQLite Bundled)"]
    end

    subgraph Platform Impls [平台特化抽象 expect/actual]
        PlayerExpect["expect class VideoPlayer"]
        PlayerAndroid["actual ExoPlayer (Android)"]
        PlayerDesktop["actual VLCj/Media (Desktop)"]
        PlayerIOS["actual AVPlayer (iOS)"]
    end

    AndroidApp --> AppUI
    DesktopApp --> AppUI
    IOSApp --> AppUI

    AppUI --> Screens
    Screens --> ViewModels
    ViewModels --> Repository
    Repository --> Network
    Repository --> Database

    Screens --> PlayerExpect
    PlayerExpect -.-> PlayerAndroid
    PlayerExpect -.-> PlayerDesktop
    PlayerExpect -.-> PlayerIOS
```

---

## 三、 詳細遷移步驟規劃 (Step-by-Step Migration Plan)

---

### 階段一：Gradle 建置與依賴配置重構 (Infrastructure & Gradle Setup)

- [ ] **1.1 統一 `gradle/libs.versions.toml` 依賴版本**
  - 確認 Compose Multiplatform (`1.9.0`)、Kotlin (`2.2.0`)、Koin (`4.1.1`)、Ktor (`3.3.1`)、Coil (`3.3.0`)、Room (`2.8.2`) 之 KMP 依賴全平台可用。
- [ ] **1.2 重構 `:core/build.gradle.kts`**
  - 開啟 `iosX64()`, `iosArm64()`, `iosSimulatorArm64()` Target。
  - 配置 `cocoapods` 或 `XCFramework` 產出，以供 iOS 專案引用。
  - 引入 `jetbrains.androidx.navigation:navigation-compose` 與 `jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose`。
- [ ] **1.3 重構 `:feature:service/build.gradle.kts`**
  - 開啟全平台 Target (`androidTarget`, `jvm`, `iosX64`, `iosArm64`, `iosSimulatorArm64`)。
  - 設定 Room Multiplatform 與 `sqlite-bundled`。

---

### 階段二：資料層與網路服務 KMP 遷移 (`:feature:service`)

- [ ] **2.1 HTML 解析器遷移至 Ksoup**
  - 將原本 Android 專用的 `JsoupHtmlParser` 替換為 `KsoupHtmlParser`（已放在 `commonMain`）。
  - 移除對 `org.jsoup:jsoup` 在 `commonMain` 的直接依賴。
- [ ] **2.2 Ktor Client 全平台引擎配置**
  - 在 `HttpModule.kt` 設定 platform-specific engine (`OkHttp` for Android, `CIO`/`Java` for Desktop, `Darwin` for iOS)。
- [ ] **2.3 Room 資料庫 KMP 遷移**
  - 將 `AnimeDataBase` 與 `AnimeDao` 遷移至 `commonMain`。
  - 使用 `Room.databaseBuilder` 配合 `expect/actual` 取得平台專屬資料庫路徑 (Android Context / Desktop User Home / iOS Documents Dir)。
- [ ] **2.4 依賴注入 (Koin Module) KMP 化**
  - 將 `DbModule` 與 `HttpModule` 調整為跨平台 Koin `module { }`。

---

### 階段三：共享 UI 與 ViewModel 遷移至 `:core/commonMain`

- [ ] **3.1 搬移與調整 UI 基礎組件 (Common Foundation)**
  - 從 `:app` 搬移至 `:core/src/commonMain/`:
    - `ui/theme/` (Color, Type, Theme, AppIcon)
    - `ui/common/foundation/` (`TvTabBar`, `TvTitleGroup`, `TvEpisodeList`, `NetworkImage`, `FocusableButton`)
    - `compose/focuskit/` (適應 Desktop 鍵盤與 iOS 觸控的焦點處理機制)
- [ ] **3.2 搬移 ViewModel 至 KMP**
  - 將 `HomeViewModel`, `DetailViewModel`, `TagViewModel`, `FeedViewModel`, `FavoriteViewModel`, `PlayerViewModel` 搬移至 `core/commonMain`。
  - ViewModel 繼承自 `androidx.lifecycle.ViewModel` (KMP 版本)，並使用 `viewModelScope`。
- [ ] **3.3 搬移 UI 畫面 (Scenes) 至 CMP**
  - 搬移 `HomeScene`, `DetailScene`, `TagScene`, `FeedScene`, `FavoriteScene` 至 `core/commonMain`。
  - 將 Android 特有 API（如 `Toast.makeText`）抽象化為 `expect/actual ToastUtils` 或共享 State 通知。
- [ ] **3.4 路由與導航 (Multiplatform Navigation)**
  - 遷移 `Router.kt` 與 `AppNavigator.kt` 至 `jetbrains.androidx.navigation.compose`。
  - 在 `commonMain` 中提供根入口 `App()` Composable。

---

### 階段四：影片播放器多平台抽象 (Video Player Expect/Actual Abstraction)

- [ ] **4.1 建立通用播放器介面 (`commonMain`)**
  - 定義 `VideoPlayerState`, `VideoPlayerAction`, `VideoPlayerSource`, `VideoPlayerController`。
  - 定義 `@Composable expect fun VideoPlayer(controller: VideoPlayerController, modifier: Modifier)`。
- [ ] **4.2 Android 平台實作 (`androidMain`)**
  - `actual` 實現：包裝現有的 ExoPlayer / Media3 實作。
- [ ] **4.3 Desktop 平台實作 (`jvmMain`)**
  - `actual` 實現：整合 `vlcj` 或 `Chaintech Media Player` / Compose Media Player。
- [ ] **4.4 iOS 平台實作 (`iosMain`)**
  - `actual` 實現：基於 `UIKitView` 內嵌 `AVPlayerViewController` / `AVPlayer`。

---

### 階段五：平台啟動端整合 (Launcher Integration)

- [ ] **5.1 Android 啟動端 (`:app`)**
  - `AnimeTvActivity.kt` 簡化為：
    ```kotlin
    class AnimeTvActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContent {
                App()
            }
        }
    }
    ```
- [ ] **5.2 Desktop 啟動端 (`:desktop`)**
  - `Main.kt` 簡化為：
    ```kotlin
    fun main() = application {
        Window(onCloseRequest = ::exitApplication, title = "Compose Anime TV") {
            App()
        }
    }
    ```
- [ ] **5.3 iOS 啟動端 (`:iosApp`)**
  - 在 `:core/iosMain` 提供 `fun MainViewController(): UIViewController = ComposeUIViewController { App() }`。
  - 在 Xcode `ContentView.swift` 中調用 `ComposeUIViewController`。

---

### 階段六：測試驗證與效能優化 (Verification & Polishing)

- [ ] **6.1 多平台編譯驗證 (Gradle Build Check)**
  - 執行 `./gradlew :app:assembleDebug` (Android 構建驗證)
  - 執行 `./gradlew :desktop:run` (Desktop 運行驗證)
  - Xcode 構建驗證 (iOS 模擬器/真機)
- [ ] **6.2 UI 與輸入控制驗證**
  - **Android TV / Remote**：測試 D-Pad 方向鍵控制與焦點移動。
  - **Desktop**：測試鍵盤方向鍵、Enter、Esc 鍵及滑鼠操作。
  - **iOS**：測試手勢觸控、SafeArea 與回上一頁滑動手勢。
- [ ] **6.3 播放器相容性測試**
  - 驗證 Sakura / HLS 串流網址在各平台的播放流暢度與字幕/集數切換。

---

## 四、 預期成果與檔案結構變更

完成遷移後，主體邏輯將集中於 `:core` 與 `:feature:service` 的 `commonMain` 中：

```
compose-anime-tv/
├── app/                      # Android 專屬啟動與權限設定 (極簡)
├── desktop/                  # JVM Desktop 啟動與視窗設定 (極簡)
├── iosApp/                   # iOS Xcode 專案與 AppDelegate/SwiftUI (極簡)
├── core/
│   └── src/
│       ├── commonMain/       # 共享 UI (Scenes, ViewModels, Theme, Navigation, Components)
│       ├── androidMain/      # Android Player (ExoPlayer), Context 專屬實現
│       ├── jvmMain/          # Desktop Player, Swing/AWT 整合
│       └── iosMain/          # iOS UIKitView, AVPlayer 整合
├── feature/service/
│   └── src/
│       ├── commonMain/       # 共享 API (Ktor), 數據模型, Ksoup HTML, Room DB
│       ├── androidMain/      # Room Android Driver
│       ├── jvmMain/          # Room JVM Driver
│       └── iosMain/          # Room Native Driver
└── dcos/
    └── cmp_kmp_migration_plan.md  # 本規劃文件
```
