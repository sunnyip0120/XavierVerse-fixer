# XavierVerse-fixer 管理指令

在遊戲內輸入 `/xvf` 指令，伺服器控制台省略開首的 `/`。所有分支要求 Minecraft 權限等級 2 或以上。權限不足時，Minecraft 可能直接顯示未知指令。指令毋須玩家實體，控制台也可使用。

## 指令速查

| 遊戲內指令 | 用途 | 會否改檔 |
| --- | --- | --- |
| `/xvf list` | 按註冊順序列出功能數量及 ID | 不會 |
| `/xvf status` | 查看所有已註冊功能目前的 ON/OFF | 不會 |
| `/xvf status <feature>` | 查看名稱、編號、ID、描述、分類、引入版本、預設與目前狀態、熱切換和熱重載能力 | 不會 |
| `/xvf on <feature>` | 儲存並立即啟用指定功能 | 狀態改變時 |
| `/xvf off <feature>` | 儲存並立即停用指定功能 | 狀態改變時 |
| `/xvf reload` | 驗證整份配置，成功後套用 | 只在須補全缺項時 |

`<feature>` 應換成 `list` 顯示的完整 ID，毋須輸入尖括號。`status`、`on`、`off` 後加空格再按 Tab，可取得註冊表中的 ID 建議。功能編號和顯示名稱不能代替 ID。

## 查看農田保護狀態

在控制台輸入以下指令。這個例子使用預設配置。

```text
xvf list
[XVF] Available features (1):
[XVF] - farmland_protection
xvf status
[XVF] Feature status:
[XVF] - farmland_protection: ON
xvf status missing
[XVF] Error: Unknown feature 'missing'.
xvf reload
[XVF] Configuration reloaded successfully.
```

在遊戲內執行 `/xvf status farmland_protection` 可查看完整資料。使用 `/xvf off farmland_protection` 恢復原版踩踏判定，`/xvf on farmland_protection` 重新開啟保護。兩者都會自動保存，毋須再重載。詳見[功能範圍](FEATURES.md)。

## 操作結果與回復

- 每則 Mod 訊息以 `[XVF]` 開首。切換成功會回報新狀態及 `Configuration saved.`。重複切換只回報已有狀態，無需再寫檔。
- 若缺少 ID，`on` 或 `off` 會提示用法。若 ID 不存在，請以 `/xvf list` 核對。Brigadier 會拒絕額外參數或無法解析的語法。
- 若配置被外部程式修改，請先檢查檔案，再執行 `/xvf reload`。儲存失敗時不會切換運行狀態。重載失敗時保留上一份有效狀態，錯誤詳情記在伺服器日誌。
- 若功能不支援即時切換，請按回覆修改配置並重載。若變更不支援熱重載，須另行安排重啟，指令不會自動重啟伺服器。

參閱[配置說明](CONFIGURATION.md)、[核心架構](ARCHITECTURE.md)及[測試記錄](TESTING.md)。
