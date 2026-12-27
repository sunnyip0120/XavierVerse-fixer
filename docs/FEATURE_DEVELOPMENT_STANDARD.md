# XavierVerse-fixer Feature Development Standard

Standard Version: 1.0.0

本規範適用於新增、修改、棄用及移除功能。修改既有功能時沿用原有編號及 ID，移除前要交代舊配置、世界資料和回復方式。正式規範的任何變更都須先記錄原因、影響範圍並取得批准。

## 1. 功能開發流程

1. 分析需求，列出觸發條件、預期結果和可觀察的驗收依據。
2. 查閱[功能登記冊](FEATURE_REGISTRY.md)、既有程式和注入點，找出重疊行為與衝突。
3. 為新功能分配下一個編號及唯一 ID，登記後再使用。
4. 複製[設計模板](FEATURE_TEMPLATE.md)，填寫規格、影響範圍和明確排除項目。
5. 以目標 Minecraft 版本的實際原始碼分析原版行為，記錄關鍵呼叫和副作用。
6. 設計技術方案，說明 Fabric API 或 Mixin 的選擇、配置、效能及回復方法。
7. 提交簡要計劃，確認開發範圍後才實作。
8. 在獨立模組內實作功能，將機制修改與管理邏輯分開。
9. 向 Feature Registry 註冊，驗證編號、ID 和查詢結果。
10. 接入 Feature Manager、Config Manager 及通用指令，驗證儲存與運行狀態一致。
11. 按驗收條件測試功能，保留環境、步驟及實際結果。
12. 執行回歸測試，對照原版和既有功能，特別檢查共用注入點。
13. 更新登記冊、受影響文件、測試記錄及已知限制。
14. 按授權建置及發布，依驗收結果選擇發布狀態。未獲發布授權時止於本機驗證。

## 2. 功能編號

採用 `XVF-NNN`，由 `XVF-001` 起按順序分配，例如 `XVF-002`、`XVF-003`。先檢查包括歷史記錄在內的最大編號，合併前再查一次，避免並行提案撞號。

編號全域唯一，與 Mod 版本獨立。改名時保留編號，移除後保留歷史，已分配的編號永不重用。

## 3. Feature ID

使用有明確語義的小寫英文 snake_case，例如 `farmland_protection`。驗證規則為 `^[a-z]+(?:_[a-z]+)*$`。禁止空格、版本號、空段、重複 ID 及挪用已移除功能的 ID。

正式發布後保持 ID 穩定。確有需要變更時，先提出舊配置鍵遷移、新舊鍵衝突處理、指令相容及回復方案，保留舊 ID 歷史並測試升級。

## 4. 功能分類

以 `FeatureCategory` 統一管理。新增分類前先取得規範變更批准，再同步更新列舉、規範及相關文件。

| Category | 適用範圍 |
| --- | --- |
| BLOCK_MECHANICS | 方塊相關機制 |
| ENTITY_MECHANICS | 生物及實體機制 |
| PLAYER_MECHANICS | 玩家相關機制 |
| WORLD_MECHANICS | 世界運行機制 |
| ITEM_MECHANICS | 物品相關機制 |
| GAME_BALANCE | 遊戲平衡調整 |
| ANTI_GRIEF | 防止非預期破壞 |

## 5. 新功能設計模板

複製以下 Markdown 或使用[同內容的獨立模板](FEATURE_TEMPLATE.md)。在 Requirements 開首寫一句功能描述，供 Feature 的 `description` 使用。每個測試案例都要列出操作和可觀察的預期結果。

```markdown
# XVF-NNN — Feature Name

## Metadata

- Feature Code:
- Feature ID:
- Feature Name:
- Category:
- Introduced Version:
- Default Enabled:
- Supports Hot Toggle:
- Supports Hot Reload:

## Requirements

## Vanilla Behavior

## Expected Behavior

## Scope

## Out of Scope

## Technical Design

## Fabric API / Mixin Targets

## Configuration

## Compatibility

## Performance Impact

## Test Cases

## Acceptance Criteria

## Rollback Strategy

## Known Limitations
```

## 6. 模組實作

| 元件 | 責任 |
| --- | --- |
| Feature | 以獨立 Java package 或模組實作統一介面，提供 `id`、`code`、`name`、`description`、`category`、`introducedVersion`、`defaultEnabled`、`supportsHotToggle`、`supportsHotReload` |
| Feature Registry | 註冊、驗證唯一性、查詢、列出功能，提供指令及 Tab 補全資料 |
| Feature Manager | 管理實際啟用狀態、切換及套用配置，提供低成本狀態查詢 |
| Config Manager | 統一讀取、驗證、補全、遷移及安全儲存配置 |
| Command Manager | 處理權限、參數與訊息，根據註冊資料調用管理器 |

所有功能共用以上管理系統，註冊後自動接入 `/xvf`。禁止另建單一功能專用的配置管理器、指令管理器或第二份運行狀態。禁止不必要的每 Tick 掃描、輪詢、第三方依賴及無用途的預留程式碼。不得用藥水效果、Datapack 或擅改 Gamerule 模擬功能。

停用後，後續事件須遵循原版行為。若既有世界資料無法復原，或某項修改需要重啟，須在規格、登記冊及操作文件說明影響和回復限制，不可宣稱可完整還原。

## 7. Mixin 開發

1. 先評估 Fabric API 事件能否精確控制目標行為。使用 Mixin 時須記錄 API 的限制及對應功能編號。
2. 用目標版本的 Yarn 核對實際 Minecraft 原始碼、目標類別、完整方法簽名、呼叫關係及注入點。記錄目標呼叫出現次數與前後的原版副作用。
3. 只攔截必要分支，避免不必要的 `@Overwrite`。不得為略過一項操作而取消包括其他行為的整個方法。檢查與其他 Mod 共用注入點的相容性。
4. 每次進入攔截點均向 Feature Manager 查詢當前狀態。停用或條件不符時沿用完整原版路徑。
5. 必要注入點須在匹配失敗時明確報錯。檢查啟動日誌、實際匹配和啟停行為，不可靜默略過注入失敗。

**XVF-001 的邊界**　先核對 Minecraft 1.21.1 的 `FarmlandBlock.onLandedUpon()` 與 `setToDirt()`。只可阻止玩家踩踏導致的泥土轉換，禁止直接取消整個 `onLandedUpon()`。保留跌落傷害、其他生物踩踏和自然退化。具體注入方式待檢查原始碼後決定。

## 8. 功能配置

統一使用 `config/xavierverse-fixer.json`。以下為結構示例，`example_feature` 只用來說明擴充方式，禁止將它加入預設配置或登記冊。

```json
{
  "configVersion": 1,
  "features": {
    "farmland_protection": { "enabled": true },
    "example_feature": { "enabled": false }
  }
}
```

- `configVersion` 為整數，目前支援 `1`。`features` 是以 ID 為鍵的物件。每項 `enabled` 必須是布林值，缺少時取該 Feature 的 `defaultEnabled`。已有的 `false` 必須保留。
- 每個專屬欄位都要定義類型、預設值、合法值或範圍及驗證方式。升級只補缺少的項目，保留未知欄位及現有有效值。涉及格式變動時須提供相容或遷移方案，避免以舊格式覆寫未知版本。
- 首次缺檔時生成預設配置。啟動遇到損毀檔案時保留原檔、警告並使用安全預設狀態。重載時先驗證整份候選配置，失敗時保留上一份有效運行狀態。
- 儲存時先寫入同目錄臨時檔，再原子替換。若不支援原子替換或寫入失敗，保留既有檔案與運行狀態，清理臨時檔並回報原因。讀寫例外不得靜默忽略。

## 9. 指令整合

使用 Fabric API Command Registration API 與 Brigadier。支援伺服器控制台及遊戲內 OP Level 2 或以上。回覆以 `[XVF]` 開頭，控制台輸出須能直接閱讀。

| 指令 | 預期結果 |
| --- | --- |
| `/xvf list` | 列出所有已註冊的 ID |
| `/xvf status` | 顯示所有功能的實際 ON/OFF |
| `/xvf status <feature>` | 顯示指定功能資料及實際狀態 |
| `/xvf on <feature>` | 成功儲存後立即啟用 |
| `/xvf off <feature>` | 成功儲存後立即停用 |
| `/xvf reload` | 全部驗證成功後才套用配置 |

通用指令透過 Feature Registry 和 Feature Manager 運作。Tab 補全直接取自 Registry，禁止硬編碼 ID。未知 ID 要明確報錯，重複操作要回報目前狀態。儲存失敗不得宣告成功或留下不一致狀態。

如功能不支援熱切換或熱重載，操作前先說明限制及所需步驟，避免半套用。只有確有專屬管理需求時才擴充指令，仍須共用管理系統。

## 10. 測試要求

每項功能按下表逐項記錄環境、前置條件、操作、預期、實際結果及證據。無法執行時留下原因及可重現的人工步驟。

| 範圍 | 最低驗證內容 |
| --- | --- |
| 行為 | 對照原版，驗證啟用效果、停用還原、運行中連續開關及無關機制 |
| 配置 | 首次生成、熱重載、重啟持久化、舊配置補全、損毀檔、無效值、寫入失敗及未知欄位 |
| 指令 | 遊戲內與控制台、權限、Tab 補全、未知 ID、重複操作 |
| 環境 | Dedicated Server 啟動及關閉、原版客戶端連線、多人、多世界及不同維度 |
| 回歸及效能 | 既有功能、其他 Mod 及原版機制相容性，檢查熱路徑成本及不必要的每 Tick 工作 |
| 建置 | Gradle Build、remapped JAR 載入、必要 Mixin 匹配及日誌 |

結果只可使用 `PASS`（已執行且符合預期）、`FAIL`（已執行但不符）、`NOT TESTED`（未執行）或 `NOT APPLICABLE`（不適用，須說明原因）。模擬測試不能代替實機結果，建置成功不能代替遊戲驗收。

## 11. 文件更新

每次變更均須檢查下列文件，只更新受影響部分。尚未建立的文件按開發階段補齊。

| 文件 | 要核對的內容 |
| --- | --- |
| `README.md`、`CHANGELOG.md` | 安裝條件、版本變更及使用者影響 |
| `docs/FEATURES.md`、`docs/FEATURE_REGISTRY.md` | 功能邊界、編號、預設值、驗收狀態及歷史 |
| `docs/CONFIGURATION.md`、`docs/COMMANDS.md` | 配置欄位、遷移、指令及權限 |
| `docs/TESTING.md`、`docs/ARCHITECTURE.md` | 驗收證據、未測項、設計及注入點 |

涉及本規範的變更須先記錄原因並取得批准，不能為遷就某個實作自行放寬規則。

## 12. 版本管理

Mod 使用 Semantic Versioning，格式為 `MAJOR.MINOR.PATCH`。首個目標版本為 `1.0.0`。以下示例均以此為基準。

| 層級 | 變更 | 例子 |
| --- | --- | --- |
| MAJOR | 不向後相容的重大架構或介面修改 | 2.0.0 |
| MINOR | 向後相容的新功能 | 1.1.0 |
| PATCH | 錯誤修正或向後相容的小型改善 | 1.0.1 |

Standard Version、`configVersion` 和 Mod 版本各自管理。新增功能不會自動提高規範或配置版本。

## 13. 功能完成條件

以下條件全部成立才可標記完成。

- [ ] 功能規格與影響範圍已確認，程式碼已實作及註冊。
- [ ] 配置、狀態管理及指令整合已完成。
- [ ] 必要功能、實機及回歸測試已執行並符合驗收條件。
- [ ] 已知限制、回復方式及受影響文件已更新。
- [ ] Gradle Build 成功，沒有未處理的阻斷性問題。

尚欠必要實機測試時，登記冊保留 `Pending Validation`，逐項標記 `NOT TESTED`。有阻斷性問題時禁止發布。若已獲發布授權且只欠部分驗證，可建立 Draft 或 Pre-release 並列出缺項，不得宣稱已全面驗證。
