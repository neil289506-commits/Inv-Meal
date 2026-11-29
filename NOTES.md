# Infinite Bone Meal（無限骨粉）— Fabric 26.3

## 功能
1. 9 個地獄之星 → 合成 **地獄之星方塊**（3x3）。方塊也能 1 → 9 還原。
2. 地獄之星方塊 **右鍵無限壓縮機** 開始（消耗 1 個，創造模式不消耗）。
3. 經過 **72000 遊戲刻**（只在區塊載入時計時，存檔後會續算）→ 機器變綠光；再右鍵取出 **無限骨粉**。
4. 無限骨粉：手動施肥、發射器不會被消耗；合成時會被消耗。
5. **花朵複製**：對一格高的小花（`#minecraft:small_flowers`）使用骨粉會掉出一朵相同的花，就像兩格高的花一樣。手持：原版骨粉（照常消耗）與無限骨粉；發射器：只有無限骨粉（原版發射器不會，需要 Mixin）。
6. 機器運作中右鍵（空手或拿別的東西）→ 顯示進度與剩餘時間。挖掉機器會退回內容物。

## 建置
```
./gradlew build            # Windows: .\gradlew.bat build
./gradlew runClient        # 開測試客戶端
```
需要 JDK 25。輸出：`build/libs/infinite-bone-meal-1.0.0.jar`

測試時可把 `InfiniteCompressorBlockEntity.PROCESS_TICKS` 暫時改小。

## 版本來源（官方）
- minecraft 26.2 / loader 0.20.1 / loom 1.19-SNAPSHOT / fabric-api 0.161.0+26.2
  ← FabricMC/fabric-example-mod 的 `26.2` 分支 `gradle.properties`
- Loom 外掛 id `net.fabricmc.fabric-loom`、Java 25、不需要 mappings（Mojang 官方名稱）
  ← docs.fabricmc.net/26.2/develop/loom

## 我已對照官方文件的 API
| 用途 | 來源 |
|---|---|
| Item 註冊（`Item.Properties.setId(ResourceKey)`、`Registry.register`） | docs.fabricmc.net/26.2/develop/items/first-item |
| Block + BlockItem 註冊（`useBlockDescriptionPrefix().setId`） | docs.fabricmc.net/26.2/develop/blocks/first-block |
| BlockEntity、`FabricBlockEntityTypeBuilder`、`useWithoutItem`、`saveAdditional/loadAdditional`（`ValueOutput/ValueInput`、`getIntOr`）、`createTickerHelper`、`Block.UPDATE_ALL` | docs.fabricmc.net/26.2/develop/blocks/block-entities |
| `UseBlockCallback`（`interact(Player, Level, InteractionHand, BlockHitResult)` → `InteractionResult`） | maven.fabricmc.net/docs/fabric-api-0.152.1+26.2 |
| `CreativeModeTabEvents.modifyOutputEvent` | maven.fabricmc.net/docs/fabric-api-0.152.1+26.2 |

## 尚未能驗證的 API（我的環境無法連到 Mojang/Fabric Maven，沒辦法實際編譯）
如果 `./gradlew build` 報錯，最可能在這些地方，把錯誤貼給我即可：
1. `BoneMealItem.useOn / growCrop / growWaterPlant` 的簽名（InfiniteBoneMealItem、ModDispenserBehaviors）
2. `OptionalDispenseItemBehavior#execute(BlockSource, ItemStack)`、`BlockSource.level()/pos()/state()`、`DispenserBlock.registerBehavior`
3. `Block#playerWillDestroy(Level, BlockPos, BlockState, Player)`
4. `Player#sendOverlayMessage`（官方範例只在客戶端呼叫；我在伺服端呼叫）
5. `FabricBlockEntityTypeBuilder` 的 import 路徑（`...object.builder.v1.block.entity`）
6. `BlockTags.SMALL_FLOWERS`、`Block.popResource(Level, BlockPos, ItemStack)`、`Level.levelEvent`
7. `Identifier.fromNamespaceAndPath`

## 我自己做的決定（可以改）
- 合成會消耗無限骨粉（你指定）。
- 無限壓縮機的合成配方你沒指定，我先放佔位：黑曜石×4 + 鐵磚×4 + 地獄之星×1（`data/infinite_bone_meal/recipe/infinite_compressor.json`）。
- 先做成「右鍵放入／取出」，沒有 GUI、不支援漏斗。
- 貼圖是程式產生的 16x16 暫用圖，可直接替換 `assets/infinite_bone_meal/textures/`。
