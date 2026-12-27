# XavierVerse-fixer 測試記錄

> 後續更新 — 使用者確認所有測試通過，v1.0.0 已轉為正式 Release。T20、T21 按使用者人工確認記為 PASS，總計 34 項 PASS，功能為 Validated。詳見[驗收確認](ACCEPTANCE_CONFIRMATION.md)。下方保留當時記錄。

## Stage 9 GitHub 發布

T29–T31、T34 已驗證為 PASS。累計 32 項 PASS、2 項 NOT TESTED，範圍限制及真人補測缺項仍按 Stage 7 報告保留。Private Repository、main、v1.0.0 Tag、Pre-release 與附件驗證見[發布記錄](PUBLICATION.md)。

## Stage 8 最終建置與交付

最終離線 clean build 及 84 項 JUnit 測試均為 PASS。交付 JAR 與 SHA-256 檔已逐位元組核對，T33 為 PASS。Stage 7 表格保留當時的結果，加入 Stage 8 後目前合計 28 項 PASS、6 項 NOT TESTED。真人連線、多人及 GitHub 項目仍待驗證。建置、校驗與交付範圍見[交付記錄](BUILD_AND_DELIVERY.md)。

## Stage 7 驗收進度

最新結果見 [T01–T34 驗證報告](STAGE_7_VALIDATION.md)。84 項 JUnit 測試通過。已在隔離伺服器驗證兩個存檔、三個維度及配置寫入失敗時的行為。原版客戶端連線及多人實測仍待完成，XVF-001 保留 `Pending Validation`。下方各階段記錄保留當時的測試範圍。

## Stage 3 核心框架

在 JDK 21 環境下，於專案根目錄執行以下 PowerShell 指令。第一行只驗證核心，第二行從頭建置並執行全部測試。

```powershell
.\gradlew.bat test --tests 'com.xavierverse.fixer.core.*'
.\gradlew.bat clean build
```

Gradle 產生的結果位於 `build/reports/tests/test/index.html` 及 `build/test-results/test/`。JUnit Jupiter 5.13.4 僅用於測試，測試功能位於 `src/test/java`。

| 驗證項目 | 結果 | 實際觀察 |
| --- | --- | --- |
| [FeatureRegistryTest](../src/test/java/com/xavierverse/fixer/core/FeatureRegistryTest.java) | PASS | 19 項。覆蓋空登記、9 個規格欄位、順序、唯讀集合、重複 ID 或編號、無效格式 |
| [FeatureManagerTest](../src/test/java/com/xavierverse/fixer/core/FeatureManagerTest.java) | PASS | 6 項。覆蓋開關獨立性、重複操作、明確停用、缺項預設、快照隔離、熱更新限制及整批拒絕 |
| Gradle 建置 | PASS | 首次沙盒內 remap 寫入失敗。已於沙盒外使用快取執行 `clean build --offline`，8 個任務完成，測試無失敗、錯誤或跳過 |
| remapped JAR | PASS | Manifest 標明 intermediary，未封裝 JUnit、測試類別或示範功能 |
| Fabric Dedicated Server | PASS | Minecraft 1.21.1、Loader 0.20.1、Fabric API 0.116.19+1.21.1。只監聽 127.0.0.1，初始化及兩個生命週期事件各出現一次。正常儲存及關閉，退出碼 0 |
| 配置持久化、管理指令、農田機制及客戶端連線 | NOT TESTED | 本階段只驗證記憶體狀態與伺服器生命週期。完整驗收會在相關功能實作後進行 |

### 重現伺服器測試

1. 準備隔離的本機 Fabric Dedicated Server 和測試世界，核對 EULA 同意狀態。使用 `server-ip=127.0.0.1`，關閉 Query 和 RCON。
2. 在 `mods/` 只放入對應 Fabric API 及本次 `build/libs/XavierVerse-fixer-1.0.0.jar`。啟動後檢查 Mod ID、初始化次數及註冊數。Stage 3 預期為 0。
3. 等候 `Done` 及 `[XVF] Server started.`，從控制台執行原版 `list`，確認能列出人數。
4. 執行 `stop`，確認所有維度已儲存、`[XVF] Server stopped.` 只出現一次、程序正常退出。檢查日誌有無錯誤。

本次 Windows 沙盒限制了 WMI 及 PDH 硬件資訊查詢。日誌有相關警告，沒有 ERROR 級別記錄。

## Stage 4 配置系統

在專案根目錄執行 `./gradlew.bat test --tests 'com.xavierverse.fixer.config.*'` 可重跑[配置測試](../src/test/java/com/xavierverse/fixer/config/ConfigManagerTest.java)。測試使用 JUnit 臨時目錄及獨立測試功能。最終離線建置使用 `clean build --offline`，37 項配置測試及 25 項核心回歸測試全數通過。

| 驗證範圍 | 結果 | 證據 |
| --- | --- | --- |
| 生成、補全與保存 | PASS | 空登記冊、加入新功能、保留明確的 false、未知欄位、無變更不寫檔、切換後重新建立管理器 |
| 熱重載 | PASS | 重新載入有效配置後，同一個唯讀介面可查到新值。缺檔、無效 UTF-8、重複鍵、錯誤版本、格式及能力限制不會改變舊快照 |
| 寫入失敗 | PASS | 實際以目錄阻擋目標檔案，另以測試回呼模擬不支援原子替換及補檔失敗。確認拒絕套用及清理臨時檔 |
| Fabric 啟動及關閉 | PASS | 沿用上面的本機測試環境，4 次均收到啟動、儲存及關閉訊息，退出碼 0 |
| 真實農田功能的開關、指令及跨重啟驗收 | NOT TESTED | 仍需 Stage 5 的指令及 Stage 6 的功能。此處的熱重載與開關結果只涵蓋 Java 介面 |

第一輪有兩個無效 JSON 案例被 Gson 接受。補上對大寫布林值和未轉義控制字元的檢查後已重測通過。

### 重現 4 次隔離啟動

每次使用同一份 JAR，啟動完成後執行原版 `list` 和 `stop`，待程序結束才修改下一輪的測試檔案。

1. 從沒有配置的測試環境啟動，確認生成版本 1 和空的 `features`，備份該檔案。
2. 加入未知功能、陣列及 null 後啟動，確認配置載入前後逐位元組相同。
3. 將測試配置截斷至 `features` 的值之前，確認顯示警告，伺服器正常啟動，原檔完全保留。
4. 恢復第 1 步備份，確認正常載入，沒有臨時檔殘留。

## Stage 5 指令系統

從專案根目錄執行 `./gradlew.bat test --tests 'com.xavierverse.fixer.command.*'` 可重跑 [XVFCommandTest](../src/test/java/com/xavierverse/fixer/command/XVFCommandTest.java)。測試使用 Brigadier 1.3.10、Minecraft 的 ServerCommandSource 權限判斷及真實臨時配置檔。測試來源以記憶體收集訊息，未連接玩家。

| 項目 | 結果 | 驗證內容 |
| --- | --- | --- |
| Brigadier 分派及回覆 | PASS | 18 項指令測試通過。含空清單、註冊順序、狀態詳情、重複操作、未知 ID、缺少或多餘參數、熱更新限制及錯誤處理 |
| 權限和補全 | PASS | 權限 0、1 無法執行 6 種用法。權限 2、3、4 可列出功能。以權限 2 驗證 status、on、off 的完整、部分及無匹配 ID 補全 |
| 核心、配置及建置 | PASS | 既有 62 項回歸通過，總計 80 項。離線 clean build 及 remapJar 成功 |
| 獨立測試副本 | PASS | 兩次啟動共執行 15 次管理指令。重啟後仍為 ON。未重載的手動修改阻止儲存，仍為 OFF。有效重載後為 ON，錯誤重載後仍為 ON |
| 交付 JAR | PASS | 在控制台執行指令速查表的 6 種用法。空登記冊回報 0 項，三個需要 ID 的分支均明確拒絕 missing，重載成功 |
| 玩家實機及 XVF-001 | NOT TESTED | 原版客戶端遊戲內訊息、Tab 顯示、真實非 OP 玩家及農田保護仍需實測 |

獨立測試副本只在工作目錄中的臨時專案加入 TestFeature，並核對兩個 JAR 的 XVFCommand.class 完全相同。寫入衝突與無效配置各產生 1 筆預期 ERROR。交付 JAR 沒有打包測試功能，運行期間沒有 ERROR。3 次伺服器程序均正常關閉，隔離配置已還原。

### 待驗證的遊戲內操作

1. 在測試伺服器以原版 1.21.1 客戶端加入。分別使用非 OP、權限等級 1 及 2 的測試帳號，核對低權限無法操作，等級 2 能查詢及重載。
2. Stage 6 註冊功能後，在 `/xvf status `、`/xvf on `、`/xvf off ` 後按 Tab，核對 `farmland_protection` 建議及部分輸入篩選。
3. 對照[指令速查](COMMANDS.md)，在遊戲中切換後從控制台查詢，重啟後再核對。重試無效重載與寫檔失敗，檢查狀態、實際遊戲效果和配置是否符合預期。測試完成後還原配置。

## Stage 6 農田保護

### 建置及載入

| 範圍 | 結果 | 觀察 |
| --- | --- | --- |
| 單元測試 | PASS | 84 項。包含 [FarmlandProtectionTest](../src/test/java/com/xavierverse/fixer/feature/farmland/FarmlandProtectionTest.java) 的 3 項規格及配置測試，另有 1 項真實功能 ID 的指令、建議及持久化測試 |
| remapped JAR | PASS | 離線 clean build 成功。檢查必要 Mixin 配置和 refmap 中的兩個方法對應，測試模組未封裝 |
| Mixin 套用 | PASS | 開啟 Mixin 詳細日誌及注入次數檢查後，觀察到 FarmlandBlockMixin 套用至 class_2344。實際開關可改變落地結果 |
| 伺服器生命週期 | PASS | 同一個 1.21.1 本機測試世界共 5 次啟動，包含 1 次未載入 XVF 的基準、2 次含驗證模組的 XVF 測試及 2 次只載入 Fabric API 和交付 JAR 的測試。均正常停止 |

### 落地方法對照

在隔離的 Fabric Dedicated Server 上使用獨立測試模組。透過 FakePlayer 子類及牛實體直接呼叫農田的落地方法，每次先放置新的農田。以 1.0 作為 fallDistance 連續呼叫 64 次，再分別傳入 8.0 及 0.25。記錄 FakePlayer 的 damage 方法收到的數值，沒有測量真人扣血或模擬完整移動過程。以下數據來自這次測試，原版隨機判定令未保護組的次數有波動。

| 情境 | 1.0 轉泥土次數 | 8.0 落地後 | 8.0 傷害參數 | 結果 |
| --- | --- | --- | --- | --- |
| 未載入 XVF | 30 / 64 | 泥土 | 5 | PASS |
| 初始 ON | 0 / 64 | 農田 | 5 | PASS |
| 指令 OFF | 30 / 64 | 泥土 | 5 | PASS |
| 指令 ON | 0 / 64 | 農田 | 5 | PASS |
| 有效重載 OFF | 36 / 64 | 泥土 | 5 | PASS |
| 無效重載，維持 OFF | 30 / 64 | 泥土 | 5 | PASS |
| 重啟後維持 OFF | 33 / 64 | 泥土 | 5 | PASS |
| 有效重載 ON | 0 / 64 | 農田 | 5 | PASS |

每組的低距離落地均保持農田。各組均以原有 mobGriefing 為 true 的環境測試牛以 4.0 落地，結果都是泥土。直接觸發隨機刻和排程刻，無作物的乾農田退化，種有小麥的乾農田保持原狀，鄰水時濕度回到 7，上方實心方塊令農田轉成泥土。每組測試前後的 Gamerule 快照相同。

無效重載故意將 enabled 設成字串，得到預期 ERROR。詳細除錯模式下有 Fabric API 的 Mixin 診斷警告。最後移除測試模組及除錯參數，恢復預設 ON，正常啟動時只見 Windows WMI 和 PDH 查詢警告，未見 ERROR。

### 待實機驗收

| 項目 | 結果 | 人工驗證方法 |
| --- | --- | --- |
| T01–T04 真人跳躍、跌落、傷害及移動 | NOT TESTED | 使用相同裝備、模式及平台，對照開關前後的連續跳躍、移動距離、落地時間、血量及方塊狀態 |
| T05、工具及村民 | NOT TESTED | 對照作物自然生長及收割、工具挖掘、村民耕作和繁殖。種有作物時沒有退化，只是其中一項檢查 |
| T17、T18、T20–T22 | NOT TESTED | 使用原版客戶端驗證非 OP、OP、Tab 顯示、多人及跨維度行為。Brigadier 測試不能代替客戶端操作 |
