# Capacity bag recipes / 容量升级包配方

> Status: **implemented.** The five items are registered, the five recipe JSON files are in
> `src/main/resources/data/sleeveofholding/recipes/`, the icons are in
> `src/main/resources/assets/sleeveofholding/textures/item/`, and the building/smoke tests and
> client recipe tests passed. The earlier five mineral-based modules have been removed.
> 状态：**已实现**。五个物品已注册，五个配方 JSON 位于
> `src/main/resources/data/sleeveofholding/recipes/`，图标位于
> `src/main/resources/assets/sleeveofholding/textures/item/`；构建、服务端冒烟测试和客户端
> 配方测试均已通过。旧的五档矿物模块已移除。

Final design (2026-12-20) / 最终设计（2026-12-20）：

- The upgrade plugs are **bags/pouches**, not leather pieces.
  升级插件是**包/袋**，不再画成皮革片。
- The four tiers are **independently craftable**; the upgrade chain is cancelled.
  四档**独立合成**，取消升级链（不消耗上一级包）。
- Names/IDs: `small_pouch`, `traveler_bag`, `explorer_satchel`, `expedition_backpack`,
  plus the new material `reinforced_leather`.
  名字/ID：小皮包/旅行皮包/探险挎包/远行背包，以及新增加固皮革。
- Capacities: `+16/+32/+64/+128 L`.
  容量：`+16/+32/+64/+128 L`。
- `Reinforced Leather` = 2 leather + 1 string + 1 iron nugget (shapeless).
  加固皮革 = 2 皮革 + 1 线 + 1 铁粒（无序合成）。
- The top tier uses an iron ingot in the center; no new iron buckle item is added.
  最高档中心使用铁锭；不新增铁扣物品。
- Only bags installed in extension slots add capacity; empty slots add nothing.
  只有装入扩展槽的包增加容量，空槽不加容量。

## Items / 物品

| Item / 物品 | ID | Role / 作用 | Capacity / 容量 |
|---|---|---|---|
| Reinforced Leather / 加固皮革 | `sleeveofholding:reinforced_leather` | Added material used by the higher bag tiers. / 高阶皮包使用的新增材料。 | — |
| Small Pouch / 小皮包 | `sleeveofholding:small_pouch` | Tier 1 upgrade bag / 第 1 档升级包 | +16 L |
| Traveler's Bag / 旅行皮包 | `sleeveofholding:traveler_bag` | Tier 2 upgrade bag / 第 2 档升级包 | +32 L |
| Explorer's Satchel / 探险挎包 | `sleeveofholding:explorer_satchel` | Tier 3 upgrade bag / 第 3 档升级包 | +64 L |
| Expedition Backpack / 远行背包 | `sleeveofholding:expedition_backpack` | Tier 4 upgrade bag / 第 4 档升级包 | +128 L |

The four bags are installed in the extension slots and add their capacity; removing the bag
removes that capacity. Empty slots add nothing. The old five mineral-based modules
(leather/iron/gold/diamond/netherite) are replaced by this set.
四个包装入扩展槽后增加对应容量，取出时移除容量；空槽不加容量。之前五档矿物命名的模块
（皮革/铁/金/钻石/下界合金）由这一套替代。

## Recipes / 配方

All crafted at a 3×3 crafting table. Outputs are 1 unless noted. All four bags use the same
cross shape; the material of the ring and the center core changes with the tier.
全部在工作台 3×3 合成。除特别说明外，输出数量为 1。四档包使用同一个十字形；圆环材料和
中心核心材料随档位变化。

| Output / 输出 | Recipe / 配方 | Materials / 材料 | Total materials / 折合总材料 |
|---|---|---|---|
| Reinforced Leather / 加固皮革 | shapeless / 无序 | 2 leather + 1 string + 1 iron nugget / 2 皮革 + 1 线 + 1 铁粒 | — |
| Small Pouch / 小皮包 | `. leather .`<br>`leather string leather`<br>`. leather .` | 4 leather + 1 string / 4 皮革 + 1 线 | 4 leather + 1 string / 4 皮革 + 1 线 |
| Traveler's Bag / 旅行皮包 | `. leather .`<br>`leather reinforced_leather leather`<br>`. leather .` | 4 leather + 1 reinforced leather / 4 皮革 + 1 加固皮革 | 6 leather + 1 string + 1 iron nugget / 6 皮革 + 1 线 + 1 铁粒 |
| Explorer's Satchel / 探险挎包 | `. reinforced_leather .`<br>`reinforced_leather string reinforced_leather`<br>`. reinforced_leather .` | 4 reinforced leather + 1 string / 4 加固皮革 + 1 线 | 8 leather + 5 string + 4 iron nuggets / 8 皮革 + 5 线 + 4 铁粒 |
| Expedition Backpack / 远行背包 | `. reinforced_leather .`<br>`reinforced_leather iron_ingot reinforced_leather`<br>`. reinforced_leather .` | 4 reinforced leather + 1 iron ingot / 4 加固皮革 + 1 铁锭 | 8 leather + 4 string + 4 iron nuggets + 1 iron ingot / 8 皮革 + 4 线 + 4 铁粒 + 1 铁锭 |

## Notes / 说明

- Each tier is craftable on its own; no tier consumes a lower bag.
  每一档都能独立合成，不消耗低一档的包。
- String moves from the center (tier 1) to the ring (tier 2 uses leather ring + reinforced
  center) and back to the center (tier 3); the top tier replaces the center string with an
  iron ingot.
  线在第 1 档位于中心，第 2 档用皮革圆环 + 加固皮革中心，第 3 档回到中心；最高档把中心
  的线换成铁锭。
- Only leather, string, iron nuggets and (top tier) an iron ingot are used; no gold, diamond
  or netherite.
  只使用皮革、线、铁粒和（最高档）铁锭；不需要金、钻石或下界合金。
- Recipe files: `small_pouch.json`, `traveler_bag.json`, `explorer_satchel.json`,
  `expedition_backpack.json`, `reinforced_leather.json` under
  `src/main/resources/data/sleeveofholding/recipes/`.
  配方文件：`src/main/resources/data/sleeveofholding/recipes/` 下的
  `small_pouch.json`、`traveler_bag.json`、`explorer_satchel.json`、
  `expedition_backpack.json`、`reinforced_leather.json`。
- All five recipe IDs were verified in the client with `/recipe give`; the custom E-screen's
  recipe book can place a 2×2 recipe from the volume inventory.
  五个配方 ID 已在客户端用 `/recipe give` 验证；自定义 E 界面配方书可以从体积背包自动放置
  2×2 配方。
