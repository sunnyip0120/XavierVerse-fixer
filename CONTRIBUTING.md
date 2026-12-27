# 參與 XavierVerse-fixer 開發

先閱讀 [AGENTS.md](AGENTS.md)、[功能開發規範](docs/FEATURE_DEVELOPMENT_STANDARD.md)及[功能登記冊](docs/FEATURE_REGISTRY.md)。功能設計、測試及完成條件以正式規範為準。本指南說明如何在本機開發及交付變更。

## 準備環境

使用 JDK 21、Git 及專案隨附的 Gradle Wrapper。以 [gradle.properties](gradle.properties) 核對 Minecraft 1.21.1、Yarn、Fabric Loader、Fabric API 和 Loom 版本。首次建置需要網絡下載依賴。先確認 `java -version` 與 `javac -version` 都指向 JDK 21。

在專案根目錄執行以下其中一組指令。

**Windows PowerShell**

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
```

**macOS 或 Linux**

```sh
sh ./gradlew --version
sh ./gradlew clean build
```

在 `build/libs/` 找到 `XavierVerse-fixer-<version>.jar`，確認 `remapJar` 已成功。測試使用 remapped JAR，排除 sources 和開發用 JAR。請在獨立的本機 Fabric Dedicated Server 測試，使用測試世界及對應版本的 Fabric API。確認同意 Minecraft EULA 後才啟動。不得讀寫正式伺服器世界或配置。

## 提案及實作

1. 在登記冊和已有 Issue 搜尋類似需求。用[功能提案模板](.github/ISSUE_TEMPLATE/feature_request.md)交代原版行為、預期差異及驗收方法。回報缺陷時使用[錯誤回報模板](.github/ISSUE_TEMPLATE/bug_report.md)。
2. 按正式規範第 1 至 5 節查核編號及 ID，複製[功能設計模板](docs/FEATURE_TEMPLATE.md)。列明哪些行為不能改，附上目標版本的原始碼分析及可回復方案。等範圍確認後才實作。
3. 按規範第 6 至 9 節建立獨立模組，完成註冊、配置及指令整合。修正既有功能時保留原有識別資料。
4. 按規範第 10 至 13 節執行功能與回歸測試、更新文件和登記冊。保留建置結果、實際測試步驟及未驗證項目。

## 分支及 Commit

預設分支為 `main`。一般貢獻從最新的 `main` 建立短期分支，如 `feat/xvf-001-farmland-protection`。首次初始化按已批准的階段計劃進行。每個 Commit 只處理一個目的，使用 Conventional Commits，例如 `docs: add feature development standard`。

提交前檢查 `git status --short` 和 `git diff --cached`，逐一檢視新增檔案。不得提交密碼、Token、API Key、測試世界、本機配置、日誌或建置輸出。保留 Gradle Wrapper。禁止 Force Push 或擅自改寫歷史。AI Agent 執行 Commit 或 Push 前必須確認當次授權涵蓋該操作。

## Pull Request

取得相應權限後，向 `main` 提交 Pull Request。依[PR 模板](.github/pull_request_template.md)連結 Issue，列出功能編號、修改原因、相容性影響及回復方法。逐項填寫測試結果，附上已移除敏感資料的證據。沒有執行的項目標記 `NOT TESTED`，並說明如何補測。根據審查結果修正後，重跑受影響的測試並同步文件。

## 發布權限

PR 合併不代表已取得發布或部署授權。建立遠端倉庫、Push、Tag、Release 或部署前，核對當次任務的授權範圍。倉庫須保持 Private，不得擅選授權協議。發布前按正式規範第 13 節核對驗收狀態，附上 remapped JAR、SHA-256 和如實列出限制的 Release Notes。
