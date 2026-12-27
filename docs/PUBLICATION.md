# v1.0.0 發布記錄

> 後續更新 — 使用者確認所有測試通過，v1.0.0 已轉為正式 Release。T20、T21 按使用者人工確認記為 PASS，總計 34 項 PASS，功能為 Validated。詳見[驗收確認](ACCEPTANCE_CONFIRMATION.md)。下方保留當時記錄。

已在 [sunnyip0120/XavierVerse-fixer](https://github.com/sunnyip0120/XavierVerse-fixer) 建立 Private Repository，原始碼及文件已 Push 至 main。

[v1.0.0 Pre-release](https://github.com/sunnyip0120/XavierVerse-fixer/releases/tag/v1.0.0) 已發布，附上 JAR 及 SHA-256 校驗檔。發布前逐一核對 GitHub 附件的名稱、大小及服務端 SHA-256 摘要。

| 驗收項目 | 結果 | 證據 |
| --- | --- | --- |
| T29 建立倉庫 | PASS | sunnyip0120/XavierVerse-fixer 已建立 |
| T30 可見性 | PASS | GitHub API 確認 private=true |
| T31 原始碼及文件 | PASS | v1.0.0 的 48 個 Git Blob 與本機提交逐一相同，後續發布文件另以 docs 提交同步 main |
| T34 發布狀態 | PASS | draft=false、prerelease=true，附件完整，Release Notes 列明未測項目 |

v1.0.0 指向初始程式提交 `68932f3a93935f96ef881a78bbec2a6b0f31c3a6`。main 後續的文件提交只補充發布狀態，不移動已發布標籤。未指定授權協議，也沒有部署至正式伺服器。

累計 T01–T34 有 32 項在各報告列明範圍內 PASS，T20 和 T21 為 NOT TESTED。XVF-001 仍為 Pending Validation，真人操作、客戶端權限及補全畫面、村民行為和其他 Mod 組合仍待補測。詳見 [Stage 7 報告](STAGE_7_VALIDATION.md)。

JAR 為 `XavierVerse-fixer-1.0.0.jar`，SHA-256 為 `2af424b773ac54162eaa832ce8f773ecc40fa5e4662ca160c4e2adbdc144502a`。校驗方式見[交付記錄](BUILD_AND_DELIVERY.md)。
