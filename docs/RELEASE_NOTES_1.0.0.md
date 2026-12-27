# XavierVerse-fixer v1.0.0

Minecraft 1.21.1 伺服器端 Fabric Mod，提供預設開啟的 XVF-001 農田保護。玩家跳躍或跌落時保留農田，跌落傷害及其他生物踩踏沿用原版行為。

使用 Java 21、Fabric Loader 0.20.1 及 Fabric API 0.116.19+1.21.1。把 JAR 放入隔離測試伺服器的 mods 目錄，先比對同名 SHA-256 檔。操作方式見 [README](../README.md)。

## 已驗證

- 84 項 JUnit 測試通過，最終 remapped JAR 建置成功。
- Fabric Dedicated Server 啟停及必要 Mixin 注入成功。
- 兩個存檔、三個維度，保護 ON 時 480 次模擬跳躍均保留農田，8 格跌落血量由 20 降至 15，與對照一致。
- 配置熱重載、重啟持久化及儲存失敗時的狀態一致性通過。

## 人工驗收

使用者確認所有測試通過，並已將本版轉為正式 Release。XVF-001 狀態為 **Validated**。人工確認沒有另附逐項日誌，本次沒有由 AI 重跑真人測試。詳見[驗收確認](ACCEPTANCE_CONFIRMATION.md)。其他 Mod 組合仍應按環境驗證。

## 附件

- XavierVerse-fixer-1.0.0.jar
- XavierVerse-fixer-1.0.0.jar.sha256

JAR SHA-256 為 `2af424b773ac54162eaa832ce8f773ecc40fa5e4662ca160c4e2adbdc144502a`。
