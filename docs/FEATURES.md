# XVF-001 — Farmland Protection

保護開啟時，玩家跳下或跌落在農田上，不會因踩踏把農田變成泥土。跌落仍可能受傷。其他生物、耕地缺水乾化和上方放置實心方塊的行為維持原版。

## Metadata

| 屬性 | 值 |
| --- | --- |
| Feature Code | XVF-001 |
| Feature ID | `farmland_protection` |
| Feature Name | Farmland Protection |
| Category | BLOCK_MECHANICS |
| Introduced Version | 1.0.0 |
| Default Enabled | true |
| Supports Hot Toggle | true |
| Supports Hot Reload | true |

## Requirements

玩家踩踏不應觸發農田轉換。保留正常移動、跳躍、跌落、傷害、工具破壞、作物生長與收割、村民耕作與繁殖。不得修改 Gamerule 或套用藥水效果。

## Vanilla Behavior

已核對 Minecraft 1.21.1 伺服器 JAR 經 Yarn 1.21.1+build.3 映射後的反編譯原始碼及位元碼。在伺服器端，落地時先按距離進行隨機判定，再檢查生物類型、玩家或 mobGriefing 條件，以及實體尺寸。全部符合後，原版呼叫一次 `setToDirt`，隨後執行父類的落地傷害處理。自然乾化和上方方塊變更有各自的呼叫位置。

## Expected Behavior

| 情境 | ON | OFF |
| --- | --- | --- |
| 玩家達到原版踩踏條件 | 保持農田 | 沿用原版轉換 |
| 玩家未達原版踩踏條件 | 不變 | 不變 |
| 非玩家生物 | 沿用原版判定 | 沿用原版判定 |
| 跌落傷害、乾化、灌溉及上方阻擋 | 沿用原版判定 | 沿用原版判定 |

## Scope

只處理 `FarmlandBlock.onLandedUpon` 中已通過原版判定的玩家踩踏轉換。判斷以 `PlayerEntity` 類型為準，包括繼承它的模擬玩家。

## Out of Scope

不修復先前已變成泥土的方塊，不保護一般挖掘或其他 Mod 直接寫入世界的變更。沒有修改實體物理、作物或村民的程式。

## Technical Design

[FarmlandProtection](../src/main/java/com/xavierverse/fixer/feature/farmland/FarmlandProtection.java) 提供功能規格。啟動時註冊一次，配置及指令共用同一個 ID。每次進入 [FarmlandBlockMixin](../src/main/java/com/xavierverse/fixer/mixin/FarmlandBlockMixin.java) 時，透過 FeatureView 讀取 Feature Manager 最新狀態。只在保護已開啟且實體是玩家時略過轉換。

## Fabric API / Mixin Targets

已檢查本專案 Fabric API 0.116.19+1.21.1 的模組原始碼，未找到可單獨控制這一次轉換的事件。使用 Fabric Loader 0.20.1 已附帶的 MixinExtras 0.5.5 [WrapWithCondition](https://github.com/LlamaLad7/MixinExtras/wiki/WrapWithCondition)。目標簽名可對照 [Yarn FarmlandBlock](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/block/FarmlandBlock.html)。

| 位置 | 核對結果 |
| --- | --- |
| 目標類別 | `net.minecraft.block.FarmlandBlock`，intermediary 為 `class_2344` |
| 外層方法 | `void onLandedUpon(World, BlockState, BlockPos, Entity, float)`，`method_9554` |
| 受保護呼叫 | `static void setToDirt(Entity, BlockState, World, BlockPos)`，`method_10125`，原版位元碼偏移 82 |
| 保留呼叫 | 偏移 93 的 `Block.onLandedUpon` 繼續呼叫 `Entity.handleFallDamage` |

注入按方法描述及目標呼叫匹配，不依賴位元碼偏移。`require = 1` 和 `allow = 1` 限定匹配一次。Mixin 配置為必要項，不取消整個外層方法，也不修改共用的 `setToDirt` 方法。

## Configuration

`config/xavierverse-fixer.json` 內的 `features.farmland_protection.enabled` 只接受布林值，缺少時補入 `true`。以 OP Level 2 或以上執行以下指令，控制台省略斜線。

```text
/xvf status farmland_protection
/xvf off farmland_protection
/xvf on farmland_protection
/xvf reload
```

## Compatibility

只需伺服器安裝。其他 Mod 若改寫同一方法，可能改變目標呼叫，須檢查啟動日誌和實際行為。原版客戶端連線已由使用者確認通過，詳見[人工驗收確認](ACCEPTANCE_CONFIRMATION.md)。

## Performance Impact

只有原版準備轉換農田時才查詢狀態並判斷實體類型。沒有新增每 Tick 掃描、檔案讀取或輪詢。未做多人負載量測。

## Test Cases

參閱 [Stage 7 驗證報告](STAGE_7_VALIDATION.md)及 [Stage 6 落地方法對照](TESTING.md)。Stage 7 在兩個存檔的主世界、地獄及終界測試。保護開啟時，480 次模擬跳躍均保留農田。從 8 格高處跌落，開關前後的血量變化均與未載入 XVF 的對照一致。

## Acceptance Criteria

玩家跳躍或高處跌落時農田保持原狀，關閉後立即恢復原版踩踏。原版傷害、物理、其他生物、農田及作物行為均須通過回歸測試。完整實機驗收前保留 `Pending Validation`。

## Rollback Strategy

執行 `/xvf off farmland_protection` 並以 `/xvf status farmland_protection` 核實。若無法啟動且日誌顯示必要注入失敗，應在停服後回復已驗證相容的 Mod 組合。功能開關不能停用載入階段的注入檢查。

## Known Limitations

Stage 7 使用 Fabric FakePlayer 模擬跳躍、碰撞及扣血，未經客戶端傳送移動封包。真人連線與操作、多人同步及村民行為已按使用者的整體確認記錄為通過。本次沒有取得逐項人工日誌，其他 Mod 組合仍須按環境驗證。作物生長與收割只測了主世界小麥。
