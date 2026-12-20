# Art source drop folder / 美术资源存放文件夹

The art specification is at
`../docs/ui-art-spec.md`.
The editable base and the markup layer are in
`../docs/ui-art-templates/`.

美术规格见
`../docs/ui-art-spec.md`；
可编辑底板和标记层在
`../docs/ui-art-templates/`。

## Asset list / 当前资源清单

All files below are final and have been copied into the mod resources.
以下文件为最终素材，已复制到模组资源目录。

- `backpack_base.png` (199×166) — final single base, copied from the owner-edited
  `docs/ui-art-templates/ui-base-template.png`.
  最终单底板，从用户修改过的 `docs/ui-art-templates/ui-base-template.png` 复制。
- `module_slot.png` (18×18) — reusable expansion-slot frame. (received and checked / 已收到并检查)
- `scrollbar_slider.png` (4×12) — vertical three-slice scrollbar thumb. (received and checked / 已收到并检查)
- `reinforced_leather.png` (16×16) — added material for the higher-tier bags. (icon approved / 图标已确认)
- `small_pouch.png` (16×16) — tier 1 upgrade bag. (icon approved / 图标已确认)
- `traveler_bag.png` (16×16) — tier 2 upgrade bag. (icon approved / 图标已确认)
- `explorer_satchel.png` (16×16) — tier 3 upgrade bag. (icon approved / 图标已确认)
- `expedition_backpack.png` (16×16) — tier 4 upgrade bag. (icon approved / 图标已确认)

The right wing from the earlier proposal has been cancelled.
之前方案中的右侧扩展翼已经取消。

## Icon source / 图标来源

- `icon-proposals/preview.png` — 8× enlarged comparison sheet plus 1× actual-size strips.
  放大对照图 + 1× 实际大小预览。
- `icon-proposals/png/*.png` — 16×16 transparent source files for the five approved icons.
  五个已确认图标的 16×16 透明源文件。
- `icon-proposals/make_icons.py` — generator; kept for future revisions.
  生成脚本；保留以便以后调整。

The five 16×16 icons were approved as the final bag/material icons. The prototypes folder is
kept as source/history, but the same PNGs are now in this folder and in the mod resource folder.
五个 16×16 图标已确认为最终升级包/材料图标。原型目录保留作为来源/历史；同样的 PNG 已放在本
文件夹和模组资源目录。

## Integration status / 接入状态

The GUI textures are in
`../src/main/resources/assets/sleeveofholding/textures/gui/`.
The item textures are in
`../src/main/resources/assets/sleeveofholding/textures/item/`.
The code uses them; see `../docs/screenshots/` for the in-game result.

界面贴图位于
`../src/main/resources/assets/sleeveofholding/textures/gui/`；
物品贴图位于
`../src/main/resources/assets/sleeveofholding/textures/item/`。
代码已使用这些资源；游戏内效果见
`../docs/screenshots/`。
