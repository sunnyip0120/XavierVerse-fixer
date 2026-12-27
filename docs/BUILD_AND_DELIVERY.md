# 建置與交付記錄

> 後續更新 — 使用者確認所有測試通過，v1.0.0 已轉為正式 Release。T20、T21 按使用者人工確認記為 PASS，總計 34 項 PASS，功能為 Validated。詳見[驗收確認](ACCEPTANCE_CONFIRMATION.md)。下方保留當時記錄。

Stage 8 完成文件及最終建置。版本為 1.0.0，功能仍為 Pending Validation。本機交付不代表完成真人驗收或 GitHub 發布。

## 重跑建置

使用 JDK 21 及專案 Gradle Wrapper 8.14.3。在專案根目錄執行。

```powershell
.\gradlew.bat clean build --console=plain
```

依賴已快取時可加 `--offline`。本次執行 `clean build --offline --console=plain --max-workers=4 --no-daemon`。確認 test、check、remapJar 和 build 成功。JUnit 報告位於 `build/reports/tests/test/index.html`。

## 產物與校驗

從 `build/libs/XavierVerse-fixer-1.0.0.jar` 取出 remapped JAR。不要交付開發用或 sources JAR。本次本機交付目錄為專案外的 `../Stage-8-delivery/`，包含 JAR 和同名 `.sha256` 檔。

在該目錄執行下列 PowerShell 指令。成功應輸出 `SHA-256 PASS`，不符時會拋出錯誤。

```powershell
$jarName = 'XavierVerse-fixer-1.0.0.jar'
$expectedLine = (Get-Content -LiteralPath "$jarName.sha256" -Raw).Trim()
$expectedHash, $expectedName = $expectedLine -split '  ', 2
if ($expectedName -ne $jarName) { throw '校驗檔名稱不符' }
$actualHash = (Get-FileHash -LiteralPath $jarName -Algorithm SHA256).Hash
if ($actualHash -ine $expectedHash) { throw 'SHA-256 不符' }
'SHA-256 PASS'
```

校驗檔格式為小寫摘要、兩個空格、JAR 檔名及換行。JAR 摘要必須在每次最終建置後重新計算。建置目錄可被 clean 清除，獨立交付副本用於保存本次結果。

## 驗收與發布

- T33 在 Stage 8 依最終交付副本及校驗檔比對。
- T20、T21 仍為 NOT TESTED，真人移動、權限畫面、村民及其他 Mod 回歸亦待補測。詳細證據保留在 [Stage 7 報告](STAGE_7_VALIDATION.md)。
- T29–T31 和 T34 留待 Stage 9 核對 Private Repository、遠端內容和 Release 狀態。不得把未完成項目寫成已通過。
- Git 候選檔案包含原始碼、文件及 Wrapper，排除世界、配置、測試工具、日誌、建置產物和憑證。發布前再檢查當時的暫存區與提交。
- 依目前驗收狀態，只能準備明列缺項的 Draft 或 Pre-release，正式穩定發布須先完成必要驗收。

## 本次文件變更

新增 README、CHANGELOG 和本文件，更新功能登記冊及測試記錄。正式程式、依賴及功能開發規範沿用 Stage 7 版本。
