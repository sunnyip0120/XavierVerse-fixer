# Stage 7 測試與驗證

> 後續更新 — 使用者確認所有測試通過，v1.0.0 已轉為正式 Release。T20、T21 按使用者人工確認記為 PASS，總計 34 項 PASS，功能為 Validated。詳見[驗收確認](ACCEPTANCE_CONFIRMATION.md)。下方保留當時記錄。

**XVF-001 仍為 Pending Validation。** T01–T34 中，27 項在表列範圍內 PASS，7 項 NOT TESTED。原版客戶端及多人連線尚未驗證。下表將伺服器模擬和真人操作分開記錄，不能據此宣稱已完成實機驗收。

## 環境及建置

Windows、Java 21、Minecraft 1.21.1 Dedicated Server、Fabric Loader 0.20.1、Fabric API 0.116.19+1.21.1。測試伺服器只綁定本機，保留 `online-mode=true`。在已快取依賴的專案根目錄執行以下指令，可重跑建置及 JUnit。

```powershell
.\gradlew.bat clean build --offline --console=plain --max-workers=4 --no-daemon
Get-FileHash -Algorithm SHA256 .\build\libs\XavierVerse-fixer-1.0.0.jar
```

- **PASS** — Gradle 執行 8 項任務，包含 `test` 和 `remapJar`。JUnit 共 84 項，失敗、錯誤及跳過均為 0。FeatureRegistry 19 項、FeatureManager 6 項、ConfigManager 37 項、XVFCommand 19 項、FarmlandProtection 3 項。
- **PASS** — `XavierVerse-fixer-1.0.0.jar` 的 SHA-256 為 `2af424b773ac54162eaa832ce8f773ecc40fa5e4662ca160c4e2adbdc144502a`，與隔離伺服器載入的副本相同。這是本輪測試識別值。正式校驗檔留待 Stage 8。
- **PASS** — 日誌確認 `FarmlandBlockMixin` 套用至 `net.minecraft.class_2344`。檢查 JAR 中的 intermediary 映射、必要 Mixin 配置及 refmap 的 `method_9554` 和 `method_10125`。沒有打包測試模組或測試類別。

## T01–T34 驗收表

| ID | 項目 | 結果 | 操作與觀察 |
| --- | --- | --- | --- |
| T01 | 反覆跳躍 | PASS | 伺服器模擬。ON 時 480 次跳躍，0 次轉泥土。 |
| T02 | 高處跌落保護 | PASS | 模擬玩家從 8 格高處落下，ON 時 15 次均保留農田。 |
| T03 | 跌落傷害 | PASS | 33 次模擬跌落均由 20 降至 15 點生命值，與未載入 XVF 的對照一致。 |
| T04 | 移動物理 | PASS | 同一維度的前進一步位移、跳躍最高點、總步數、跌落步數及最大下落速度均與模擬對照相同。 |
| T05 | 生長與收割 | PASS | 主世界小麥在 11 組測試均達成熟階段 7，模擬玩家收割後找到小麥掉落物。 |
| T06 | 其他生物踩踏 | PASS | 以牛觸發落地方法，距離參數 4，33 組均轉泥土。 |
| T07 | 自然退化 | PASS | 在乾燥農田執行 randomTick，空地轉泥土，有小麥則保留農田。 |
| T08 | Gamerule | PASS | 33 組操作前後的完整 Gamerule NBT 相同，原始碼無寫入規則。 |
| T09 | list | PASS | 控制台執行 `xvf list`，列出唯一登記的 `farmland_protection`。 |
| T10 | status | PASS | 鎖檔失敗後顯示 ON，讀取已儲存的 OFF 重啟後顯示 OFF。 |
| T11 | status 詳情 | PASS | 查詢 ID 得到 XVF-001、名稱、狀態、預設 ON、可熱切換及重載。 |
| T12 | on | PASS | OFF 後執行 on，立即保護。重複執行提示已開啟。 |
| T13 | off | PASS | 兩個存檔均即時恢復踩踏，OFF 的 15 次高處落地均轉泥土。 |
| T14 | 有效 reload | PASS | 將 enabled 寫成布林值 false 並重載，無須重啟便恢復踩踏。 |
| T15 | 無效 reload | PASS | 將 enabled 改為字串 `"true"`，重載報錯，原有 OFF 行為和錯誤檔內容保留。 |
| T16 | 重啟持久化 | PASS | 修正配置為 false、重載並正常停服，重啟後核對狀態及踩踏結果。 |
| T17 | 非 OP 權限 | PASS | 無 Level 2 權限的模擬玩家透過實際指令分派器執行 6 種管理指令，全被拒絕。 |
| T18 | Tab 補全 | PASS | 伺服器 Brigadier 在 Level 2 為 status、on、off 的 `farm` 前綴回傳完整 ID。低權限無建議。客戶端顯示另列。 |
| T19 | 無效 ID | PASS | status、on、off 使用 `missing`，均回傳未知功能錯誤。 |
| T20 | 原版 1.21.1 加入 | NOT TESTED | 尚無已登入的原版客戶端連線結果。 |
| T21 | 多人環境 | NOT TESTED | 未有兩名真人同時加入測試。 |
| T22 | 多世界及維度 | PASS | 先後載入兩個獨立存檔，每個均在主世界、地獄及終界測試 ON 和 OFF。未測同時託管多個存檔。 |
| T23 | 儲存失敗 | PASS | Windows 鎖定配置後嘗試 off，寫入被拒。原檔逐位元組相同，沒有殘留暫存檔，狀態與踩踏行為都維持 ON。 |
| T24 | 每 Tick 掃描 | PASS | 檢查正式程式的事件註冊和 Mixin，僅有指令、啟停及特定落地呼叫，無週期掃描。 |
| T25 | 可部署 JAR | PASS | remapJar 產物在僅裝 Fabric API 和 XVF 的隔離伺服器成功啟動、查詢、重載和停服。 |
| T26 | 開發規範 | PASS | 已檢查[功能開發規範](FEATURE_DEVELOPMENT_STANDARD.md)的測試及驗收要求。 |
| T27 | AGENTS.md | PASS | [專案指引](../AGENTS.md)已連結規範並要求開發前閱讀。 |
| T28 | 功能登記冊 | PASS | [登記冊](FEATURE_REGISTRY.md)有唯一 XVF-001 條目，ID 正確且保留 Pending Validation。 |
| T29 | GitHub Repository | NOT TESTED | Stage 9 建立後比對帳號及倉庫名稱。 |
| T30 | 可見性 | NOT TESTED | Stage 9 檢查遠端為 Private。 |
| T31 | Push | NOT TESTED | Stage 9 比對遠端 main 與本機提交及檔案清單。 |
| T32 | 敏感資料 | PASS | 本機 Git 候選檔名、文字常見憑證模式、Wrapper 雜湊和忽略規則檢查未發現異常。目前沒有暫存檔或提交，發布前須複查。 |
| T33 | SHA-256 校驗檔 | NOT TESTED | Stage 8 產生正式檔案後，對最終 JAR 重新計算並比對檔名和摘要。 |
| T34 | Release 狀態 | NOT TESTED | Stage 9 對照驗收結果、標籤及附件。未完成實機驗證時保留缺項說明，不能標為全面通過。 |

## 隔離伺服器實測數據

建置指令只涵蓋 JUnit。以下由獨立的本機 Fabric 測試模組在伺服器執行。對照組載入 Fabric API 及測試模組，沒有 XVF。兩個存檔共用同一伺服器配置，以第二個存檔目錄的 `level.dat` 和區塊儲存日誌確認切換成功。

每組在三個維度各重設濕潤農田 32 次，由兩個 FakePlayer 輪流跳躍，每次重新開始。模擬玩家解除 FakePlayer 的免傷設定，沿用遊戲扣血處理。測試依次呼叫 `jump`、`travel` 和 `handleFall`，用實際碰撞判斷落地。各組另在每個維度做一次 8 格跌落。表內分子為農田變成泥土的次數，分母為操作次數。

| 存檔 | 測試情境 | 開關 | 跳躍轉泥土 | 高處落地轉泥土 |
| --- | --- | --- | --- | --- |
| A | 未載入 XVF | 對照 | 50/96 | 3/3 |
| A | 初始配置 | ON | 0/96 | 0/3 |
| A | 指令關閉 | OFF | 65/96 | 3/3 |
| A | 指令開啟 | ON | 0/96 | 0/3 |
| A | 鎖檔後嘗試關閉 | ON | 0/96 | 0/3 |
| A | 重載有效配置 | OFF | 64/96 | 3/3 |
| A | 拒絕無效配置 | OFF | 56/96 | 3/3 |
| A | 修正配置並重啟 | OFF | 60/96 | 3/3 |
| A | 重啟後開啟 | ON | 0/96 | 0/3 |
| B | 切換存檔 | ON | 0/96 | 0/3 |
| B | 指令關閉 | OFF | 56/96 | 3/3 |

總共 1,056 次跳躍。一般跳躍有隨機判定，OFF 的 301/480 與對照的 50/96 不要求次數相同。各維度每 32 次跳躍共 384 個移動步驟，最高約 1.2522 格，前進一步約 0.1 格。8 格跌落需 16 步，最大下落速度約每步 1.0248 格。

- **PASS** — 以固定種子 115 呼叫小麥 randomTick 至成熟，經生存模式破壞流程收割並查找掉落物。這是加速測試，未量度自然生長耗時。三個維度另以鐵鏟驗證正常挖掘。
- **PASS** — 對照、載入 XVF、重啟、移除測試模組後啟動、第二存檔共 5 組啟停日誌，均完成世界儲存。兩筆預期 ERROR 分別來自鎖檔引發的 `AccessDeniedException` 及錯誤配置類型。其他組沒有 ERROR。移除測試模組後的啟動只見 Windows 硬件查詢警告。
- **測試修正** — 初次試跑在遠處區塊未能找到收割掉落物，改到出生點區塊並確認測試前沒有物品，再重跑對照及所有組別。第二存檔最初按顯示名稱判斷，發現名稱沿用伺服器設定，改查實際儲存目錄後重跑。兩項修正均只涉及測試工具。結束時已停服、移除測試模組及恢復 ON。

## 真人補測清單

以下各項均為 **NOT TESTED**。只在隔離世界測試。記錄 JAR 摘要、客戶端版本、權限、存檔、維度、操作、預期與實際結果。若不符，保留去除個人資料的日誌和重現步驟。

1. **T20 原版連線** — 在測試伺服器只安裝 Fabric API 與 XVF，保持正版驗證。以未裝 Mod 的 Minecraft Java 1.21.1 從本機連至日誌顯示的連接埠。確認能進入、移動、互動及重新加入，沒有缺少 Mod 或封包錯誤。
2. **T01–T04 真人移動及血量** — 在同一測試世界副本先建立無 XVF 對照。用無裝備、無效果的滿血生存玩家，在平坦灌溉農田上測試步行、連跳 32 次及從距田面 8 格高處落下。每次恢復血量和農田。載入 XVF 後分別以 ON 及 OFF 重做。ON 應保留農田，OFF 應恢復踩踏，三組的移動及傷害應一致。
3. **T17–T18 客戶端權限與 Tab** — 用非 OP、Level 1 和 Level 2 測試身分重新連線，對 `/xvf status farm`、`/xvf on farm`、`/xvf off farm` 按 Tab。只有 Level 2 應看到完整 ID 並能執行管理指令。低權限直接輸入完整指令也應被拒。
4. **T21 多人及 T22 跨維度同步** — 兩名玩家同時加入，一人切換保護，另一人分別在同一區塊及不同維度跳躍。交換角色並重新連線，核對雙方畫面、方塊狀態、傷害和伺服器記錄。確認開關即時生效，無方塊回彈或斷線。
5. **農業回歸** — 用相同世界副本保留原有 Gamerule、光照、食物、床位與工作站。分別觀察對照、ON 與 OFF 的小麥自然成熟、收割、村民收成、補種及繁殖，確認與對照一致。若對照本身無法觸發，先修正場地再測。

補測後更新本表、[功能規格](FEATURES.md)及[功能登記冊](FEATURE_REGISTRY.md)。歷次測試詳見[測試記錄](TESTING.md)。
