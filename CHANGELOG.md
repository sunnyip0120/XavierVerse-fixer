# 更新記錄

## 1.0.0 — Pre-release

本版仍為 Pending Validation，尚未完成原版客戶端及真人多人驗收。

已發布至 Private Repository，附件包含 remapped JAR 與 SHA-256 檔。詳見[發布記錄](docs/PUBLICATION.md)。

### 新增

- 模組化 Feature Registry、Feature Manager 及唯讀狀態查詢介面。
- JSON 配置版本 1，支援缺項補全、熱重載、未知欄位保留及原子寫入。
- `/xvf` 管理指令，權限等級 2，支援功能 ID 補全、狀態及即時開關。
- XVF-001 `farmland_protection`，預設 ON，只略過玩家踩踏造成的農田轉泥土。
- 功能規範、登記冊、功能模板、Issue 和 PR 模板，以及開發與操作文件。

### 驗證

- 84 項 JUnit 測試通過，Fabric Dedicated Server 啟停及必要 Mixin 注入通過。
- 兩個存檔、三個維度的模擬玩家測試中，ON 時 480 次跳躍均保留農田。
- 模擬跌落扣血、牛踩踏、乾化、工具挖掘、主世界小麥收割及配置錯誤處理符合對照結果。
- 完整範圍及補測步驟見 [Stage 7 報告](docs/STAGE_7_VALIDATION.md)。實機、多人、村民行為與其他 Mod 組合仍待驗證。
