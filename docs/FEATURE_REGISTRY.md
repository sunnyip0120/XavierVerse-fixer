# XavierVerse-fixer 功能登記冊

分配編號前先查本表及下方歷史，按[功能開發規範](FEATURE_DEVELOPMENT_STANDARD.md)登記。表內的版本及開關能力在驗收前均為目標規格。

| Code | Feature ID | Name | Category | Introduced | Default | Hot Toggle | Hot Reload | Development Status | 已知限制 | 棄用版本 | 移除版本 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| XVF-001 | farmland_protection | Farmland Protection | BLOCK_MECHANICS | 1.0.0 | ON | Yes | Yes | Validated | 自動化及伺服器模擬通過，人工驗收由使用者確認。其他 Mod 組合按環境驗證 | — | — |

使用者已確認所有測試通過，並將 v1.0.0 轉為正式 Release，詳見[人工驗收確認](ACCEPTANCE_CONFIRMATION.md)。

## 如何解讀

- **Development Status** 記錄開發與驗收進度。`Pending Validation` 代表仍待驗證，不能據此推斷已上線。
- **Default** 只指定缺少該功能配置時的初始值。實際 ON/OFF 由 Feature Manager 管理，可用 `/xvf status farmland_protection` 查詢。伺服器切換開關時毋須改表。
- **Hot Toggle** 指透過指令即時開關，**Hot Reload** 指在伺服器運行期間重新讀取配置。兩項能力須分開驗證。

## 歷史記錄

| 階段 | Code | 變更 |
| --- | --- | --- |
| Stage 2 | XVF-001 | 首次登記 `farmland_protection`，待 Stage 6 實作及 Stage 7 驗證。 |
| Stage 6 | XVF-001 | 已接入註冊表、配置、指令和 Mixin。詳見[功能規格](FEATURES.md)及[測試結果](TESTING.md)。 |
| Stage 7 | XVF-001 | 驗證模擬玩家移動及扣血、作物收割、指令權限、存檔與配置錯誤處理。詳見[驗證報告及補測步驟](STAGE_7_VALIDATION.md)。 |
| Stage 8 | XVF-001 | 完成文件、最終建置與 SHA-256 交付校驗。保留 Pending Validation，詳見[交付記錄](BUILD_AND_DELIVERY.md)。 |
| Stage 9 | XVF-001 | 已 Push 至 Private Repository，發布附 JAR 和校驗檔的 v1.0.0 Pre-release。保留 Pending Validation，詳見[發布記錄](PUBLICATION.md)。 |

改名時保留編號，記錄舊名與新名。棄用或移除時保留原列，填上相應版本並補記原因、遷移方法及受影響的 ID。歷史編號和 ID 永不挪給其他功能。
