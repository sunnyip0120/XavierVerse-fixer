# XavierVerse-fixer 核心架構

適用於 Stage 6。伺服器端入口為 [XavierVerseFixer](../src/main/java/com/xavierverse/fixer/XavierVerseFixer.java)，套件為 `com.xavierverse.fixer`。啟動時先註冊[功能登記冊](FEATURE_REGISTRY.md)中的 XVF-001，再載入配置及管理指令。

## 從註冊到查詢

1. 每個功能以 [Feature](../src/main/java/com/xavierverse/fixer/core/Feature.java) 描述固定規格，包括 ID、編號、名稱、描述、[分類](../src/main/java/com/xavierverse/fixer/core/FeatureCategory.java)、引入版本、預設值及兩種熱更新能力。這些資料不會隨開關而變。
2. [FeatureRegistry](../src/main/java/com/xavierverse/fixer/core/FeatureRegistry.java) 在建構時一次接收全部功能。它驗證 ID、編號和必要欄位，再複製成不可變的註冊資料。重複 ID 或編號會阻止初始化。歷史編號及已移除 ID 仍要查閱登記冊。
3. [ConfigManager](../src/main/java/com/xavierverse/fixer/config/ConfigManager.java) 讀取 Fabric 配置目錄，以已驗證的開關建立 [FeatureManager](../src/main/java/com/xavierverse/fixer/core/FeatureManager.java)。只有缺少的項目才採用預設值。
4. 在遊戲事件發生時呼叫 `XavierVerseFixer.features().isEnabled(id)`。每次都讀最新快照，無需讀取磁碟、掃描所有功能或鎖定讀取。不要將回傳的布林值快取到下一次事件。

## 介面及失敗處理

| 操作 | 行為 |
| --- | --- |
| `registry.find(id)` | 找不到時回傳空的 Optional，適合先驗證指令參數 |
| `registry.all()`、`registry.ids()` | 按註冊順序提供唯讀清單及 ID 集合，供狀態顯示和 Tab 補全使用 |
| `config.features().isEnabled(id)` | 查詢已註冊的 ID。未知 ID 會報錯，避免把程式接線錯誤當成已停用 |
| `config.setEnabled(id, enabled)` | 檢查熱切換能力。回傳 true 表示已儲存並改變狀態，false 表示原先已符合要求 |
| `config.reload()` | 讀取完整配置。缺項回到預設值。格式錯誤或不支援熱重載的狀態變更會令整批失敗 |
| `config.features().snapshot()` | 取得當刻的不可變狀態。需要按順序列出時應依照 Registry 的順序查表 |

寫入操作會依次執行。管理器在本機記憶體內建立及驗證候選狀態，成功後只替換一次 `volatile` 快照。已取得的舊快照不會改變。

## 配置與狀態一致性

- [ModConfig](../src/main/java/com/xavierverse/fixer/config/ModConfig.java) 使用 Minecraft 隨附的 Gson 解析文件，保留未知資料，只把已註冊功能的布林開關交給核心。格式及回復步驟見[配置說明](CONFIGURATION.md)。
- [FeatureView](../src/main/java/com/xavierverse/fixer/core/FeatureView.java) 只提供查詢。指令必須透過 ConfigManager 修改配置，禁止直接使用核心的純記憶體寫入方法。
- ConfigManager 依次執行切換及重載。FeatureManager 檢查熱切換或熱重載能力，準備完整快照，再執行儲存回呼。成功後才發布，失敗時舊快照仍然可讀。
- [AtomicConfigFile](../src/main/java/com/xavierverse/fixer/config/AtomicConfigFile.java) 將候選內容寫入同目錄臨時檔，比對磁碟原文後執行原子替換。失敗時嘗試清理臨時檔並傳回例外。若讀取的是完整有效的配置，重載不會寫檔。

## 指令系統

伺服器入口完成配置初始化後，透過 Fabric API v2 的 `CommandRegistrationCallback` 將 [XVFCommand](../src/main/java/com/xavierverse/fixer/command/XVFCommand.java) 註冊到 Brigadier。每次重建指令樹都沿用同一個 ConfigManager。

- 根節點 `xvf` 要求 `ServerCommandSource.hasPermissionLevel(2)`，所有子指令共用。補全回呼也檢查權限。處理指令時不依賴玩家實體。
- `list` 和 ID 補全共用 `registry.ids()`。狀態總覽從同一份快照按註冊順序列出，詳情則合併功能規格及當前狀態。
- `on` 和 `off` 共用切換邏輯，呼叫 `config.setEnabled`。只有實際成功儲存後才顯示已保存。`reload` 呼叫 `config.reload()`。
- [管理指令](COMMANDS.md) 的正常回覆使用 `sendFeedback`，不廣播給其他管理員。已處理的錯誤使用 `sendError`，詳細讀寫例外留在伺服器日誌。處理成功或重複操作回傳 1，已處理的錯誤回傳 0。無權限或無法解析的輸入由 Brigadier 拒絕。

## XVF-001 農田踩踏

[FarmlandProtection](../src/main/java/com/xavierverse/fixer/feature/farmland/FarmlandProtection.java) 保存固定規格。由 [Mixin 配置](../src/main/resources/xavierverse_fixer.mixins.json) 載入的 [FarmlandBlockMixin](../src/main/java/com/xavierverse/fixer/mixin/FarmlandBlockMixin.java) 在原版踩踏判定通過後查詢即時開關。保護啟用且實體屬於 PlayerEntity 時，略過該次泥土轉換。隨後的父類落地處理仍然執行。完整簽名、注入點及限制見[功能規格](FEATURES.md)。

## 伺服器日誌

[XVFLog](../src/main/java/com/xavierverse/fixer/core/XVFLog.java) 使用 SLF4J，統一加上 `[XVF]`。入口記錄已註冊數量，Fabric 的 `SERVER_STARTED` 和 `SERVER_STOPPED` 事件分別記錄啟動及關閉。沒有註冊每 Tick 工作。

參閱[驗證方法](TESTING.md)及[功能開發規範](FEATURE_DEVELOPMENT_STANDARD.md)。
