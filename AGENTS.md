# XavierVerse-fixer 開發指引

本文件適用於整個 Repository 的 AI Coding Agents。保留並遵守適用的上層指引，不得擅自覆蓋或移除。回覆及專案說明使用繁體中文，保留程式識別字和專業術語原文。

## 開始前

1. 先閱讀本文件、適用的上層與子目錄指引、[貢獻指南](CONTRIBUTING.md)及相關專案規範。檢查 Git 分支、工作目錄及既有變更，保留使用者的工作。
2. 新增、修改、棄用或移除功能前，必須閱讀 [docs/FEATURE_DEVELOPMENT_STANDARD.md](docs/FEATURE_DEVELOPMENT_STANDARD.md)，並查閱 [docs/FEATURE_REGISTRY.md](docs/FEATURE_REGISTRY.md)。檢查現有及歷史編號、ID、注入點與潛在衝突。
3. 重要開發操作前先提出簡要計劃，等使用者確認後執行。只完成當次獲批範圍。不得擅自修改正式開發規範、另選授權協議或改變其他功能的預設狀態。

## 技術邊界

- 目標為 Minecraft 1.21.1、Java 21、Fabric、Yarn 及伺服器端環境。維持原版客戶端相容性。使用專案的 Gradle Wrapper，禁止引入不必要的依賴。
- v1.0.0 的遊戲機制修改只限 XVF-001。不得擅加未要求的功能、輪詢或每 Tick 掃描，不得修改 Gamerule、以藥水效果或 Datapack 代替實作。
- 遵循既有核心架構。功能模組須透過 Feature Registry 註冊、由 Feature Manager 查詢運行狀態、由 Config Manager 管理配置。不得繞過管理器或複製一套狀態及指令系統。
- 優先使用 Fabric API。採用 Mixin 前核對目標版本原始碼和方法簽名。XVF-001 只攔截玩家踩踏造成的轉換，禁止取消整個 `onLandedUpon()`。每次觸發均須查詢當前開關。

## 驗證及交付

- 執行修改所需的測試和回歸檢查，更新受影響文件及登記冊。程式變更須建置，涉及注入或伺服器行為時要在隔離環境驗證。不得操作正式世界或配置。
- 記錄檔案、變更、驗證方法、結果及限制。如實使用 `PASS`、`FAIL`、`NOT TESTED`、`NOT APPLICABLE`。未實測不得標記通過。
- 禁止提交密碼、Token、API Key、憑證或其他敏感資料。檢查新增及暫存檔案，排除本機環境、測試資料及建置輸出。
- 每次核對當前授權。未獲授權不得 Commit、Push、建立遠端倉庫、建立 Tag、發布 Release 或部署。初始化任務的授權不延續至後續任務。禁止 Force Push、擅改 Git 歷史、覆蓋同名倉庫或將倉庫公開。
