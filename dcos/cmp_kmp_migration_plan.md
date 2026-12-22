# compose-anime-tv 逐步改寫規劃（CMP / KMP）

> 本文件取代 2026-12-22 的初版規劃。初版把 `kmp_step` 分支的骨架寫成 main 現況，
> 且缺驗收標準；本版以實際 code 與 git 盤點為基準，逐步執行、逐步驗證。
> 分支：`rewrite/cmp-stepwise`（自 main 開出）。每一步一個 commit，push 後以
> GitHub Actions 驗證，通過才進下一步。完成後以 `--no-ff` merge 回 main，
> 保留逐步 commits（不 squash），讓 history 看得出版本演進。

## 1. 現況盤點（main @ 845557f，實測）

- 2021-05 初版，Compose 1.0 世代寫法；2022-04 Hilt 改 Koin 後停滯；
  2025-10 已升級一波（Gradle/AGP/Kotlin、Compose BOM、Coil 3、version catalog、
  JetBrains Compose、OkHttp 改 Ktor、Ksoup、core/service 換 KMP plugin）但未改完。
- 模組只有 `:app`（純 Android，68 個 kt，含全部 Scene/ViewModel/Router/focuskit/播放器）、
  `:core`（7 個 kt）、`:feature:service`（25 個 kt）。沒有 desktop / iosApp。
- `:core`、`:feature:service` 用 KMP plugin 且宣告 commonMain 依賴，但程式碼 100% 在
  androidMain，commonMain 目錄不存在，target 只有 android + jvm，無 iOS target。
- 早期痕跡：UI 全 Material2（material3 依賴已宣告但未使用）、Accompanist 0.30.1
  （insets/pager/systemuicontroller，皆已淘汰）、ExoPlayer 2.15.0（Media3 之前）、
  FreeReflection、buildSrc 死碼、catalog 660 行多數未使用、大量舊 repository
  （jcenter/aliyun 等）。
- 版本：Gradle 8.13、AGP 8.13.1、Kotlin 2.2.0、CMP 1.9.0、compileSdk 36、minSdk 23（app）。
- 其他分支：`feature/kmp`（2022 年嘗試，分岔太久不可 merge，僅參考）；
  `kmp_step`（2026-12-22 模板骨架 + service 搬移，未完成，僅挑用）。

## 2. 目標

- 架構比照 JetBrains 現行範例：`shared`（KMP/CMP 共用模組）+
  `androidApp` / `iosApp` / `desktopApp` 薄入口。只要 Android、iOS、Desktop。
- 順序：Android 先過 → Android + iOS 都可編譯/運作 → 最後加 Desktop player。
- Parser 純 Kotlin（Ksoup），移除 Jsoup / Hson。
- Library 逐步升級至 CMP 1.12 / 1.13 世代（1.10/1.11 起效能大幅提升），不一次跳。
- 移除 buildSrc，版本統一由 `gradle/libs.versions.toml` 控制。
- Compose compiler 採 Kotlin 統一版（Kotlin 2.0+ 內建 compose compiler plugin），
  不回退早期「compiler 與 Kotlin 分開搭配」的舊制；歷史演進由逐步 commits 呈現。
- iOS 以 GitHub Actions（macos runner）編譯驗證，並嘗試產出 IPA
  （無簽名憑證時做 simulator/unsigned build 並打包 artifact，記錄限制）。

## 3. 版本目標與相容性（2026-12-23 查證）

| 項目 | 現況 | 目標世代 | 備註 |
|---|---|---|---|
| Gradle | 8.13 | 9.4.1 起，視 AGP 需求往上 | AGP 9.1 需 Gradle 9.3.1+；AGP 9.2 需 9.4.1+ |
| AGP | 8.13.1 | 9.1.1 / 9.2 起 | AGP 9 禁止 `com.android.library` 與 `kotlin.multiplatform` 同模組，改 `com.android.kotlin.multiplatform.library` |
| Kotlin | 2.2.0 | 逐步往 2.4.20 | CMP 1.13 要求 Kotlin 2.4.20 |
| CMP | 1.9.0 | 1.10 → 1.11 → 1.12 → 1.13 分段 | 1.13 需 compileSdk 37.1、minSdk 24 |
| KSP / Room / Koin / Ktor / Coil | 見 catalog | 隨 Kotlin/CMP 世代同步 | 每段查證相容性再升 |

原則：工具鏈一組一組升（Gradle+AGP、Kotlin+KSP、CMP+lifecycle/navigation），
每組一個 commit、CI 過才進下一組；不追求一次到最新，追求每步可運作。

## 4. 逐步清單與驗收

驗收定義：該步 commit push 後，GitHub Actions 對應 job 全綠。
Android job：`assembleDebug`。iOS job（加入後）：macos runner 編譯
iosSimulatorArm64 並嘗試打包。Desktop job（加入後）：desktop compile。

### 階段 0：驗證基礎
- [x] 自 main 開 `rewrite/cmp-stepwise`，加 Android CI（assembleDebug），baseline 通過

### 階段 1：建置清理（不改行為）
- [x] 本規劃文件定版
- [x] 移除 buildSrc 死碼 + root build 註解殘留
- [x] 清理 repositories（移除 jcenter 等舊來源，保留 google/mavenCentral/gradlePluginPortal/jitpack 等必要者）
- [x] 清理 catalog 未使用條目（舊 Android Support、舊 compose compiler 殘留等）

### 階段 2：工具鏈逐步升級
- [x] Kotlin 2.2.0 → 2.2.20（AGP 9 / CMP 1.10 前置）
- [x] Gradle 8.13 → 9.4.1 + AGP 8.13.1 → 9.1.1（core/service 改 com.android.kotlin.multiplatform.library + androidLibrary DSL、app 改 built-in Kotlin；AGP 9.2.1 因 CMP 1.9 資源 plugin 不相容先用 9.1.1，CMP 升上來後再評估）
- [x] Kotlin 2.2.20 → 2.3.20
- [x] Kotlin 2.3.20 → 2.4.20（CMP 1.13 前置）
- [x] CMP 1.9.0 → 1.10.3 → 1.11.1 → 1.12.2 → 1.13.0（lifecycle 2.11.0、navigation 2.10.0、compileSdk 37、minSdk 24 同步；CI 平台套件名 platforms;android-37.0）

### 階段 3：淘汰 API 替換（Android 上先行，每項獨立 commit）
- [x] Accompanist insets → 官方 WindowInsets
- [x] Accompanist pager → Foundation Pager（userScrollEnabled=false 取代拖曳吞噬 hack）
- [x] Accompanist systemuicontroller → WindowCompat 官方做法
- [x] Material2 → Material3（色票與字級沿用 M2 值保原貌）
- [x] ExoPlayer 2.15 → Media3 1.11.2（Android 播放流程驗證點；真機播放待使用者驗證）

### 階段 4：service 層進 commonMain
- [x] service 程式碼 androidMain → commonMain（parser/repository/Room/DI 全搬，平台差異 expect/actual）
- [x] Parser 純 Kotlin：Ksoup 取代 Jsoup/Hson，移除相關依賴（ResponseTest 以 jvmTest 復活，CI 執行 fixture 回歸測試）
- [x] Ktor engine 分平台（Android/Desktop=CIO、iOS=Darwin）
- [x] Room KMP 2.8.5（sqlite-bundled、KSP 分 target、DB 路徑 expect/actual、保留 app-anime-db 檔名）
- [x] Koin DI KMP 化（core DI/Toast 進 commonMain，core 加 iOS targets）
- [x] service 加 iOS targets + iOS CI job（macos 編譯驗證；IPA 待 iosApp 階段）

### 階段 5：UI 進 commonMain 與模組重組
- [x] UI/ViewModel/導航/theme/focuskit 進 commonMain（core 為共享 UI 模組，AnimeTvAppContent 為三平台共用入口）
- [x] 模組重組為 shared + androidApp + iosApp + desktopApp（薄入口；service 併入 shared）
- [x] 平台差異 expect/actual：播放器（Android Media3；Desktop JavaCvPlayer；iOS stub 待 AVPlayer）、Toast（共用 overlay）、系統列、焦點/輸入（focuskit 共用 + Escape 等鍵位）
- [ ] Android + iOS CI 全綠（Android/Desktop 已綠；iOS job 多次因 GitHub macOS hosted runner 未取得而取消，非程式錯誤，待 runner 可用時驗證）

### 階段 6：Desktop
- [x] desktopApp 入口可編譯（CI desktop job）
- [x] Desktop player 整合（JavaCvPlayer 1.0.0 JitPack 引擎 + SkiaVideoSink，JavaCV 裁剪至 FFmpeg；真機播放待使用者驗證）

### 階段 7：收尾
- [x] 規劃文件進度更新、README 更新
- [ ] 完工回報，待使用者 review OK 後才 merge 回 main（保留逐步 commits、不 squash），
      merge 後刪掉其他分支（feature/kmp、kmp_step、rewrite/cmp-stepwise），只留 main，
      並確認 main CI 通過。merge 與刪分支不在自動執行範圍。

## 5. 決策記錄

- 分支策略：單一 `rewrite/cmp-stepwise` 線性推進，每步小 commit；不 force-push。
- Merge 方式：完工待使用者 review OK 後才 merge；保留每步 commit、不 squash，
  history 可逐段看出工具鏈與架構演進。merge 後刪其他分支，只留 main。
- Player（兩層，分清介面與引擎）：
  - 介面層：`cybernhl/ComposeMultiplatformMediaPlayer`（fork Chaintech 後重建
    interface/處理層），`:media_player` KMP library，Desktop 原 vlcj 部分已改為
    使用者自己的 JavaCV 引擎。優先以 JitPack 依賴
    `com.github.cybernhl.ComposeMultiplatformMediaPlayer:media_player:1.0.58`
    （或更新 tag）；相容性卡住時改 submodule/composite build 引原始碼修改。
  - 引擎層：`CMingTseng/JavaCvPlayer`，借鑒 ExoPlayer/Media3 的 API 設計，
    JavaCV/FFmpeg 核心。打包只取播放功能：JavaCV 只留 FFmpeg 部分，
    Gradle 排除 OpenCV 等不需要的 bytedeco 模組與 classifier，避免包體膨脹。
  - 整合順序：先在 Android 升級 Media3 驗證播放流程（本專案原為 ExoPlayer），
    Android+iOS 可動後再接 Desktop player。README 多為 fork 原文，以 code 為準。
  - 實際整合（2026-12-23）：Desktop 直接以 JitPack 依賴 JavaCvPlayer 引擎層
    （core/core_ui_compose/core-video-skia 1.0.0 + lib-common-lite），接在共用
    PlatformPlayer 抽象之後，未引入 media_player 介面層（避免其 WebView/JavaFX
    等額外依賴）；JavaCV 以 exclude 裁剪至 FFmpeg。iOS 播放器仍為 stub，
    待 AVPlayer 整合（介面已預留）。
- Compose compiler：統一版（見第 2 節）。
- 驗證：本機環境 Gradle daemon 受限，統一用 GitHub Actions；Android 先行，
  iOS 用 macos runner，Desktop 用 ubuntu runner 編譯。
- 既有 debug 簽名設定維持不動，避免破壞 CI；正式簽名不在本規劃範圍。
- 遇到 library 無 KMP 版或平台限制：記錄於此，採最接近目標的替代方案繼續，
  不停等。

## 6. 進度記錄

- 2026-12-23：baseline CI 通過（run 51113020434，assembleDebug）。
- 2026-12-23：規劃文件定版、移除 buildSrc、CI docs-only 略過（run 51115093999 通過）。
- 2026-12-23：repositories 與 catalog 清理完成，CI 通過（run 51116449494）。階段 1 完成。
- 2026-12-23：Kotlin 2.2.0 → 2.2.20、KSP 同步，CI 通過（run 51117642245）。
- 2026-12-23：Gradle 9.4.1 + AGP 9.1.1 + CMP 1.10.3 + KSP 2.3.16 升級完成，CI 通過（run 51121228832）。過程中修：KSP built-in Kotlin 相容、CMP 1.9 資源 plugin 與 AGP 9 不相容、KSP common 設定改 kspAndroid。
- 2026-12-23：工具鏈到達 Kotlin 2.4.20 / CMP 1.13.0 / compileSdk 37 / minSdk 24，CI 通過（run 51133010288）。階段 3 完成：Accompanist 移除、Material3、Media3 1.11.2。
- 2026-12-23：階段 4/5/6 完成：service+UI 全 commonMain、Room KMP、模組重組
  shared+androidApp+iosApp+desktopApp、Desktop JavaCvPlayer 整合、iosApp +
  unsigned IPA CI。Android/Desktop CI 綠；iOS CI 以 macos runner 驗證中。
  剩餘：iOS AVPlayer、真機播放驗證、使用者 review 後 merge。
- 2026-12-23：iOS CI 多次 queued 後因 macOS hosted runner 未取得而取消
  （macos-latest/macos-15 皆然，macos-14 已不支援），屬外部限制；
  iOS 編譯/IPA 尚待 runner 可用時驗證，程式與 workflow 已就緒。
