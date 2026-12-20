# Volume rules and overrides / 体积规则与覆盖

This document describes how Sleeve of Holding resolves an item's volume, how to add data-pack rules, where the override files live, and how to use the commands.

本文说明袖里乾坤如何解析物品体积、如何添加数据包规则、覆盖文件的位置，以及如何使用指令。

## 1. Resolution order / 解析顺序

For each non-empty `ItemStack`, the first matching layer wins:

对每个非空 `ItemStack`，第一个匹配的层级生效：

1. Per-stack NBT override / 单组物品 NBT 覆盖
2. Global item-ID override from the config file / 配置表中的全局物品 ID 覆盖
3. Exact item rule from data packs / 数据包精确物品规则
4. Tag rule from data packs, sorted by descending `priority`, then by load order / 数据包标签规则，按 `priority` 降序、再按加载顺序
5. Automatic estimate / 自动估算

`/sleeve volume get` prints which layer supplied the current value.  
`/sleeve volume get` 会显示当前数值来自哪一层。

> **Important / 重要**
>
> Global overrides are keyed only by registered item ID and intentionally ignore NBT. Different named blades that share one item ID and differ only in NBT all receive the same global volume. A per-stack override can still make one group different.
>
> 全局覆盖只按注册物品 ID 区分，并刻意忽略 NBT。共用同一个物品 ID、只在 NBT 上区分的不同刀种，会使用同一个全局体积。单组覆盖仍然可以让某一组物品使用不同数值。

## 2. Data-pack rule files / 数据包规则文件

Place JSON files at:

将 JSON 文件放在：

```text
data/<namespace>/volume_rules/<file>.json
```

The mod's built-in default file is:

模组内置的默认文件是：

```text
data/sleeveofholding/volume_rules/base.json
```

Other mods and modpacks can add their own files in any namespace. All files are reloaded by `/reload`. Invalid individual rules are logged and skipped.

其他模组和整合包可以在任意命名空间下添加自己的文件。所有文件都可通过 `/reload` 重新加载。无效的单条规则会被记录并跳过。

### File shape / 文件结构

Both forms are accepted:

以下两种形式都可以：

```json
{
  "rules": [
    { "item": "minecraft:apple", "volume_l": 0.01 },
    { "tag": "forge:ingots", "volume_l": 0.25, "priority": 100 }
  ]
}
```

```json
[
  { "item": "minecraft:apple", "volume_l": 0.01 },
  { "tag": "forge:ingots", "volume_l": 0.25, "priority": 100 }
]
```

### Rule fields / 规则字段

| Field / 字段 | Required / 必填 | Meaning / 含义 |
|---|---|---|
| `item` | exactly one of `item`/`tag` / 与 `tag` 二选一 | Registered item ID / 注册物品 ID |
| `tag` | exactly one of `item`/`tag` / 与 `item` 二选一 | Item tag; the mod checks `stack.is(tag)` at runtime / 物品标签，运行时用 `stack.is(tag)` 判断 |
| `volume_l` | yes / 是 | Unit volume in liters, positive, rounded to integer milliliters / 单件体积（升），必须为正数，最终四舍五入到整数毫升 |
| `priority` | no / 否 | Integer, default 0; larger wins among matching tag rules / 整数，默认 0；多个匹配标签规则中数值大者生效 |

- Exact-item rules outrank every tag rule, regardless of priority.
- If the same exact item is declared more than once, the declaration with the higher `priority` wins; equal-priority conflicts are logged and the first loaded rule is kept.
- Tag rules from all files are sorted by descending priority, then by file path and rule index. Equal-priority tag conflicts are therefore deterministic.

- 精确物品规则始终高于任何标签规则，与优先级无关。
- 同一精确物品被多次声明时，`priority` 更高的规则生效；优先级相同的冲突会记录日志并保留先加载的规则。
- 所有文件的标签规则按优先级降序，再按文件路径和规则序号排序。因此同等优先级的标签冲突结果也是确定的。

Unknown item IDs are skipped with a warning. A tag that currently has no items simply never matches.  
未知物品 ID 会警告并跳过。当前没有任何物品的标签只是不会匹配。

## 3. Automatic estimate / 自动估算

Used only when no override or rule matches. Stack maximums are never changed by volume.

仅在没有任何覆盖或规则匹配时使用。体积永远不会改变堆叠上限。

| Item category / 物品类别 | Unit volume / 单件体积 |
|---|---|
| `BlockItem` (including shulker boxes and backpack items represented as blocks) / `BlockItem`（包括潜影盒和以方块物品形式存在的背包） | 0.5 L |
| Equipment: Forge tool/armor tags, armor, tiered tools/weapons, shields, projectile weapons, tridents, shears, fishing rods, flint and steel / 装备：Forge 工具/盔甲标签、盔甲、带等级的工具/武器、盾牌、弹射武器、三叉戟、剪刀、钓鱼竿、打火石 | 1.0 L |
| Other items with max stack size 1 / 其他最大堆叠数为 1 的物品 | 1.0 L |
| Max stack size ≤ 16 / 最大堆叠数不超过 16 | 0.25 L |
| Everything else / 其余物品 | 0.01 L |

The order is significant: a `BlockItem` is a block even if it is also wearable; equipment is checked before the generic "max stack size 1" bucket.

顺序很重要：`BlockItem` 即使可以穿戴也先按方块算；装备会先于普通的“最大堆叠数为 1”分支检查。

## 4. Global override file / 全局覆盖文件

Path / 路径:

```text
config/sleeveofholding/volume_overrides.json
```

Format / 格式:

```json
{
  "overrides": {
    "minecraft:anvil": 2.0,
    "slashblade:slashblade": 1.5
  }
}
```

Keys are registered item IDs; values are unit volumes in liters. A bare `{ "item": volume }` object is also accepted, but the wrapped form is recommended. The file is read at startup and rewritten by the global command.

键是注册物品 ID，值是单件体积（升）。也接受裸 `{ "物品": 体积 }` 对象，但推荐使用带 `overrides` 的形式。文件在启动时读取，全局指令会立即重写它。

The override table deliberately contains no NBT conditions. To change one specific stack, use the NBT override

覆盖表刻意不包含 NBT 条件。要修改某一组特定物品，请使用 NBT 覆盖

```text
sleeveofholding:volume_ml
```

which is stored on that stack. It travels with the item and is copied when the stack is copied.

它保存在该堆叠上，随物品移动，并在堆叠被复制时一起复制。

## 5. Commands / 指令

The command root is `/sleeve`.

指令根为 `/sleeve`。

```text
/sleeve volume get
/sleeve volume global set <liters>
/sleeve volume global clear
/sleeve volume stack set <liters>
/sleeve volume stack clear
```

`liters` accepts values from `0.001` to `1,000,000`. The value is stored in integer milliliters.  
`liters` 接受 `0.001` 到 `1,000,000` 的数值，内部按整数毫升保存。

Examples / 示例:

```text
# All registered items with this item ID (including NBT variants) use 0.75 L.
/sleeve volume global set 0.75

# Only the held stack uses 0.05 L; other stacks with the same item ID do not change.
/sleeve volume stack set 0.05

# Print the effective value and where it came from.
/sleeve volume get

# Remove one of the two override layers.
/sleeve volume global clear
/sleeve volume stack clear
```

Write commands require permission level 2.  
写入指令需要权限等级 2。

## 6. Configuration / 配置

Common Forge config / Forge 通用配置:

```text
config/sleeveofholding-common.toml
```

| Key / 键 | Default / 默认 | Range / 范围 | Meaning / 含义 |
|---|---|---|---|
| `baseCapacityLiters` | `128.0` | `0.001`–`1,000,000` | Starting main-inventory capacity / 主背包基础容量 |
| `moduleSlots` | `2` | `0`–`8` | Number of capacity-module slots / 容量模块槽数量 |

The config is shared by logical client and server. Player-specific capacity and module data are stored separately later.  
该配置由逻辑客户端与服务端共用。玩家个人的容量与模块数据将在后续步骤中单独保存。

## 7. Adding a rule for another mod / 为其他模组添加规则

1. Find the item ID or a suitable Forge item tag.
2. Add a rule under a datapack folder, either inside the mod JAR or as a datapack in the world.
3. Run `/reload` and use `/sleeve volume get` while holding the item.
4. If only one stack needs a special value, use `/sleeve volume stack set`.

1. 找到物品 ID 或合适的 Forge 物品标签。
2. 在数据包目录中添加规则，可以放在模组 JAR 里，也可以作为世界数据包。
3. 执行 `/reload`，手持物品用 `/sleeve volume get` 验证。
4. 如果只有一组物品需要特殊值，使用 `/sleeve volume stack set`。

## 8. Notes / 注意事项

- The default rule values are balance defaults, not physical truth. Modpack authors can override them with data packs.
- Volume data is recomputed from rules instead of being cached in item NBT. Only explicit per-stack overrides live in NBT.
- All calculations use integer milliliters; the UI will display liters.
- Stacking stays vanilla: a stack never holds more than its item-specific maximum because of small volume.
- Partially removing from a row does not merge or shift other rows; only an emptied row is removed and later rows shift forward.

- 默认规则数值是平衡设定，不是物理真理，整合包作者可以通过数据包覆盖。
- 体积由规则重新计算，不缓存在物品 NBT 中。NBT 里只保存显式的单组覆盖。
- 所有计算使用整数毫升，界面显示升。
- 堆叠完全按原版：体积小不会让一个堆叠超过该物品自己的最大堆叠数。
- 部分取出不会合并或移动其他行；只有被取空的行会删除，后面的行随即前移。
