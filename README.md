# XavierVerse-fixer

Minecraft 1.21.1 的伺服器端 Fabric Mod。v1.0.0 提供 XVF-001 農田保護，預設開啟，阻止玩家踩踏把農田變成泥土，同時保留跌落傷害。

目前狀態為 **Validated**。84 項 JUnit 測試和隔離伺服器模擬已通過，使用者已確認所有測試通過，並將 v1.0.0 轉為正式 Release。詳見[人工驗收確認](docs/ACCEPTANCE_CONFIRMATION.md)、[歷次測試](docs/STAGE_7_VALIDATION.md)及[交付記錄](docs/BUILD_AND_DELIVERY.md)。

## 環境

| 項目 | 本次驗證版本 |
| --- | --- |
| Minecraft Java Dedicated Server | 1.21.1 |
| Java | 21 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |

Mod 只安裝在伺服器。原版客戶端連線按使用者確認記為通過。其他 Mod 組合需按實際環境驗證。

## 安裝及使用

1. 準備獨立的 Minecraft 1.21.1 Fabric 測試伺服器，先備份世界和配置，並閱讀及接受 Minecraft EULA。
2. 停服後，把 `XavierVerse-fixer-1.0.0.jar` 和對應的 Fabric API 放入伺服器 `mods/`。先按[校驗步驟](docs/BUILD_AND_DELIVERY.md)比對摘要。
3. 啟動伺服器，確認日誌有 `[XVF] Server started.`。首次缺檔會生成 `config/xavierverse-fixer.json`。
4. 在控制台輸入 `xvf status farmland_protection`，確認狀態為 ON，依[補測清單](docs/STAGE_7_VALIDATION.md#真人補測清單)驗證遊戲行為。

遊戲內指令要求權限等級 2 或以上。控制台省略開首斜線。

| 指令 | 用途 |
| --- | --- |
| `/xvf list` | 列出功能 |
| `/xvf status` | 查看全部狀態 |
| `/xvf status farmland_protection` | 查看農田保護詳情 |
| `/xvf on farmland_protection` | 儲存並即時開啟 |
| `/xvf off farmland_protection` | 儲存並即時關閉 |
| `/xvf reload` | 驗證並重載配置 |

關閉後恢復原版踩踏判定。保護不會修復已變成泥土的方塊，也不阻止挖掘、乾化或其他生物踩踏。跌落仍會扣血。完整行為見[功能規格](docs/FEATURES.md)。

## 建置

使用 JDK 21，在專案根目錄執行。

```powershell
.\gradlew.bat clean build
```

macOS 或 Linux 使用 `sh ./gradlew clean build`。首次需要網絡下載依賴，依賴齊全後可加入 `--offline`。可部署的 remapped JAR 位於 `build/libs/XavierVerse-fixer-1.0.0.jar`，JUnit 報告位於 `build/reports/tests/test/index.html`。校驗及交付方法見[建置與交付](docs/BUILD_AND_DELIVERY.md)。

## 文件

- [更新記錄](CHANGELOG.md)
- [配置](docs/CONFIGURATION.md)及[管理指令](docs/COMMANDS.md)
- [架構](docs/ARCHITECTURE.md)、[功能登記冊](docs/FEATURE_REGISTRY.md)及[測試記錄](docs/TESTING.md)
- [功能開發規範](docs/FEATURE_DEVELOPMENT_STANDARD.md)及[功能模板](docs/FEATURE_TEMPLATE.md)
- [貢獻指南](CONTRIBUTING.md)及 [AI 開發指引](AGENTS.md)

尚未指定授權協議。[GitHub 倉庫](https://github.com/sunnyip0120/XavierVerse-fixer)為 Private。[v1.0.0 正式 Release](https://github.com/sunnyip0120/XavierVerse-fixer/releases/tag/v1.0.0) 已附上 JAR 和校驗檔。詳見 [Release Notes](docs/RELEASE_NOTES_1.0.0.md)及[發布驗證](docs/PUBLICATION.md)。
