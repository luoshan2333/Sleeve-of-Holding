# Sleeve of Holding — UI art specification / 界面美术资源规格

This is the revised single-base layout. It replaces the earlier 218/254 multi-wing proposal:
there is **no right wing**, expansion slots live in the left slot panel, capacity/row text is
under the crafting grid, and the scrollbar sits beside the 3×9 backpack grid inside the main
window.

这是修改后的“单底板”布局，取代之前 218/254 的多翼方案：**没有右翼**，扩展槽都在左侧扩展槽
区；容量/行数文字在合成格下方；滚动条在主窗口内 3×9 背包格右侧。

The code now implements this layout using the 199×166 base in `art-source/backpack_base.png`
(copied from the owner-edited `docs/ui-art-templates/ui-base-template.png`), the received
module-slot/scrollbar textures and the approved 16×16 bag icons.

Mechanic note: `module_slot.png` is only the 18×18 visual background for an expansion slot.
Capacity is added by an upgrade-bag **item** installed in that slot; an empty slot adds 0 L.
The design now uses four bag tiers (small pouch, traveler's bag, explorer's satchel,
expedition backpack).

机制说明：`module_slot.png` 只是扩展槽的 18×18 视觉底板。容量由安装在槽内的升级包**物品**
增加；空槽本身不增加容量。当前设计为四档皮包（小皮包、旅行皮包、探险挎包、远行背包）。

代码现已使用 199×166 底板实现此布局；底板来自 `art-source/backpack_base.png`（由用户修改过的
`docs/ui-art-templates/ui-base-template.png` 复制），并接入了收到的模块槽/滚动条贴图和已确认的
16×16 皮包图标。

## 1. How to edit and mark / 如何修改和标记

Do not draw from scratch. Open the 1× template and paint over it:

不要从零画。直接打开 1× 模板修改：

- Editable base: [ui-art-templates/ui-base-template.png](ui-art-templates/ui-base-template.png)
  (**199×166**, resized by the owner / 已由用户调整)
- 4× preview of the template:
  [ui-art-templates/ui-base-template-4x.png](ui-art-templates/ui-base-template-4x.png)
- Transparent markup layer:
  [ui-art-templates/ui-markup-overlay.png](ui-art-templates/ui-markup-overlay.png)
- Annotated guide:
  [ui-art-layout-guide.png](ui-art-layout-guide.png)

1. Paint the final UI on a copy of `ui-base-template.png` (or a longer canvas if you need more
   room).
2. Open `ui-markup-overlay.png` in the same editor as a layer on top of your base.
3. Move/resize/delete the colored boxes so they mark the final positions:
   - **Red 18×18 boxes** — every possible expansion slot (one box per slot; currently 8 red
     boxes are pre-positioned in the left panel).
   - **Blue rectangle** — capacity/row-range text area.
   - **Green rectangle** — scrollbar track.
4. Send back the clean edited base plus the edited markup layer (or one flattened copy with
   the same colored boxes drawn on it). No need to tell me coordinates in words; I will read
   the boxes from the image.

1. 在 `ui-base-template.png` 的副本上画最终界面（不够大可以扩展画布）。
2. 在你自己的图像编辑软件里把 `ui-markup-overlay.png` 放在最上层。
3. 移动、缩放或删除色框，标出最终位置：
   - **红色 18×18 框**：每个可能的扩展槽一个框（现在左侧预置了 8 个）。
   - **蓝色矩形**：容量/行数文字区域。
   - **绿色矩形**：滚动条轨道。
4. 把干净的底板和改好的标记层一起发回（或者把色框直接画在同一张图上）。不用口述坐标，
   我会从色框读取位置。

If you do not use layers, just draw the same red/blue/green outlines on a copy and send it.
如果不会用图层，就在副本上用同样的红/蓝/绿线条圈出也可以。

If the clean base and markup layer have different dimensions, please keep the **clean base's
final size** and make the markup layer match it. If you need a different canvas size, tell me
the final size once.

如果干净底板和标记层尺寸不同，请以**最终底板尺寸**为准，并让标记层与它一致。最终画布尺寸
需要改变时告诉我一次即可。

## 2. Required files / 必交文件

| File / 文件 | Size / 像素尺寸 | Purpose / 用途 | Expectations / 期望 |
|---|---|---|---|
| `backpack_base.png` | **199×166** | One complete static base: left 23px expansion-slot panel + 176×166 main inventory window. / 一张完整静态底板：左侧 23px 扩展槽区 + 176×166 主物品栏窗口。 | Includes panel frames, all static slot wells, player-preview backdrop, capacity plaque at (121,56), scrollbar track at (192,83), and the crafting→result arrow. No module slot frames, no slider, no text, no item icons, no player. / 包含面板框、所有静态槽位凹槽、玩家预览底板、(121,56) 的容量读数底板、(192,83) 的滚动条轨道、合成→结果箭头。不要画模块槽框、滑块、文字、物品图标和玩家。 |
| `module_slot.png` | **18×18** | Reused expansion-slot frame; the code draws it for each active module slot. / 可复用扩展槽框；代码会为每个启用模块槽绘制一块。 | 16×16 item interior starting at (1,1), 1px frame. No item baked in. / 内部物品区为 (1,1) 起 16×16，外圈 1px 框。不要把物品画进去。 |
| `scrollbar_slider.png` | **4×12** | Scrollbar thumb. / 滚动条滑块。 | Vertical three-slice: 3px top cap, 6px tileable middle, 3px bottom cap. The code uses it in a 4×54 track; slider height varies from 12 to 54. / 垂直三段：顶部 3px、可平铺中段 6px、底部 3px。代码会画在 4×54 的轨道中，滑块高度在 12–54 之间变化。 |
| `reinforced_leather.png` | 16×16 | Added material for higher bag tiers. / 高阶皮包使用的新增材料。 | Transparent background; darker folded/stitched leather with 1–2 iron-colored rivets or studs. / 透明背景；较深色、层叠缝线感更强的皮革，可带 1–2 个铁色铆钉。 |
| `small_pouch.png` | 16×16 | Tier 1 upgrade bag (+16 L) / 第 1 档升级包。 | Small drawstring leather pouch: cinched top, simple string tie, brown leather. / 小号抽绳皮袋：顶部收口、简单绳结、棕色皮革。 |
| `traveler_bag.png` | 16×16 | Tier 2 upgrade bag (+32 L) / 第 2 档升级包。 | Slightly larger leather bag with a flap or short shoulder strap; reinforced stitching; distinct from the small pouch. / 比小皮包稍大，带翻盖或短肩带、加固缝线，轮廓要和基础款区分。 |
| `explorer_satchel.png` | 16×16 | Tier 3 upgrade bag (+64 L) / 第 3 档升级包。 | Explorer's satchel: flap, side pocket, iron buckle/hardware, darker trim. / 探险挎包：翻盖、侧袋、铁扣/五金、较深包边。 |
| `expedition_backpack.png` | 16×16 | Tier 4 upgrade bag (+128 L) / 第 4 档升级包。 | Large backpack silhouette: two shoulder straps, top flap, iron buckles/frame, most detailed tier. Must still read clearly at 16×16. / 大背包轮廓：双肩带、顶盖、铁扣/支架，细节最多，但在 16×16 下仍要一眼看出是背包。 |

The four upgrade items are **bags/pouches**, not leather pieces. The old
`leather/iron/gold/diamond/netherite_capacity_module` names have been replaced by this bag
set.

四档升级物品是**包/袋**，不要画成皮革片。旧的
`leather/iron/gold/diamond/netherite_capacity_module` 名称已由这套升级包替代。

Icon rules / 图标规则:

- All five icons: **16×16**, transparent background, 1px dark outline, no text, no background
  plate, consistent vanilla-style pixel art.
- 五个图标统一：**16×16**、透明背景、1px 深色描边、不要文字、不要背景底板、统一原版像素画风。
- The four bags should be readable by silhouette alone: small pouch → travel bag → satchel →
  backpack. The higher tiers may show more straps, flaps, compartments and iron hardware.
- 四个包要靠轮廓就能区分：小皮袋 → 旅行皮包 → 挎包 → 背包。高阶可以增加肩带、翻盖、隔层和
  铁质五金，但不要堆到看不清。
- The reinforced leather material should look like a material (folded hide / stitched patch),
  not another bag; iron-colored rivets show that it is reinforced.
- 加固皮革应看起来像材料（折叠皮革/缝补皮片），而不是又一个包；铁色铆钉用来表现加固。

Received and integrated / 已收到并接入:

- `backpack_base.png` (199×166) — copied from the owner-edited base template.
- `module_slot.png` (18×18) and `scrollbar_slider.png` (4×12).
- `reinforced_leather.png` and the four bag icons (16×16) — the approved prototypes from
  `art-source/icon-proposals/`.

All files are in `art-source/` and in
`src/main/resources/assets/sleeveofholding/textures/`.
全部文件已放入 `art-source/` 和
`src/main/resources/assets/sleeveofholding/textures/`。

## 3. Layout map / 布局坐标

All coordinates are logical 1× GUI pixels from the top-left.
所有坐标都是从左上角起算的逻辑 1× GUI 像素。

| Element / 元素 | Top-left / 左上角 | Size / 尺寸 | Notes / 说明 |
|---|---|---|---|
| Left expansion-slot panel / 左侧扩展槽区 | (0,0) | 23×166 | Up to 8 module slots; no right wing. / 最多 8 个模块槽；没有右翼。 |
| Main inventory window / 主物品栏窗口 | (23,0) | 176×166 | Same fixed vanilla positions as below. / 下面的固定原版位置不变。 |
| Possible module-slot frames / 可能的扩展槽框 | (3, 3 + 20×i), i=0–7 | 18×18 each | Visual overlay positions; actual code slot item positions are (4, 4 + 20×i). / 叠加框位置；代码物品位置为 (4, 4+20×i)。 |
| Armor wells / 护甲槽凹槽 | (30,7), (30,25), (30,43), (30,61) | 18×18 | Items at (31,8), (31,26), (31,44), (31,62). / 物品位置分别为 (31,8)、(31,26)、(31,44)、(31,62)。 |
| Offhand well / 副手槽凹槽 | (99,61) | 18×18 | Item at (100,62). / 物品位置 (100,62)。 |
| 2×2 crafting wells / 2×2 合成凹槽 | (120,17), (138,17), (120,35), (138,35) | 18×18 | Items at (121,18), (139,18), (121,36), (139,36). / 物品位置分别为 (121,18)、(139,18)、(121,36)、(139,36)。 |
| Result well / 结果槽凹槽 | (176,27) | 18×18 | Item at (177,28). / 物品位置 (177,28)。 |
| Player-preview backdrop / 玩家预览底板 | (49,8) | 49×70 | Code draws the player model on top. / 代码在上面绘制玩家模型。 |
| Capacity plaque / 容量读数底板 | (121,56) | 54×24 | Code draws capacity/range text over it; move the blue box if this must shift. / 代码在上面绘制容量/行数文字；如果位置要变，移动蓝框。 |
| 3×9 backpack grid / 3×9 背包格 | (30 + 18×col, 83 + 18×row) | 18×18 each | 27 wells; items at (31 + 18×col, 84 + 18×row). / 27 个凹槽；物品位置为 (31+18×col, 84+18×row)。 |
| Hotbar 9 wells / 快捷栏 9 槽 | (30 + 18×col, 141) | 18×18 | Items at (31 + 18×col, 142). / 物品位置为 (31+18×col, 142)。 |
| Scrollbar track / 滚动条轨道 | (192,83) | 4×54 | Inside the main window, right of the 3×9 grid. The slider moves vertically along the track. / 在主窗口内，位于 3×9 背包格右侧。滑块沿轨道垂直移动。 |
| "Crafting" label area / “Crafting”文字区 | (120,6) | about 48×9 | Drawn by code; do not bake text in. / 由代码绘制，不要把文字画进美术。 |

The base includes fixed static item-slot wells; slot item icons are drawn one pixel down/right
from each well. Module-slot wells are **not** in the base; they are separate overlay stamps.
底板包含固定的静态物品槽凹槽；物品图标画在凹槽右下 1 像素处。模块槽凹槽**不**在底板里，而是
单独的叠加块。

## 4. What the code draws / 代码绘制的内容

- All item icons and stack counts.
- Player model.
- Capacity and row-range text (currently `#404040` / `#606060`; tell me if a light color is
  needed for a dark plaque).
- Tooltips, slot highlight, hover effects.
- The scrollbar slider position/height inside the green-marked track.

- 所有物品图标和堆叠数量。
- 玩家模型。
- 容量/行数文字（当前用 `#404040` / `#606060`；如果读数底板偏暗需要浅色字，告诉我）。
- 提示框、槽位高亮、悬停效果。
- 滑块在绿色框轨道内的位置/高度。

## 5. Current code integration notes / 当前代码接入说明

- `BackpackMenu` uses `BASE_WIDTH=199`, `MAIN_X_OFFSET=23`, `HEIGHT=166`. There is no right
  wing and no separate rail.
- Up to 8 module slots are placed in the left panel. The code draws `module_slot.png` at
  `(3, 3+20×i)` for each active slot; module items sit at `(4, 4+20×i)`.
- The base already includes the static slot wells, player-preview backdrop, capacity plaque at
  `(121,56)`, scrollbar track at `(192,83)` and the crafting arrow. The code draws the base,
  module frames, scrollbar slider, labels, item icons and the player model.
- Capacity/range text is drawn inside the `(121,56)` 54×24 plaque, using the current 27-row
  window for the range.
- The recipe-book button is drawn at `(176,58)` (20×18) because the base has no dedicated button
  area. Toggling it shifts the 199px screen to the right of the 147px recipe book; the custom
  position formula keeps the two from overlapping while the window is at least 379 GUI pixels
  wide.
- `BackpackScreen` implements `RecipeUpdateListener` and hosts the vanilla
  `RecipeBookComponent`. The menu extends `RecipeBookMenu<CraftingContainer>`; its custom
  placement sources ingredients from the hotbar, offhand/armor and the full volume inventory.
- The scrollbar track height is 54 and the slider height is 12–54, drawn from the three-slice
  `scrollbar_slider.png`.
- Creative mode keeps the vanilla creative screen. Its INVENTORY tab's player-inventory area is
  backed by the player's `inventoryMenu`, whose main slots are replaced with volume viewport
  slots on both sides. The mouse wheel scrolls the volume rows, and the destroy-item slot clears
  the whole volume inventory through a dedicated packet.
- Ordinary container screens show 27 volume rows at a time. A 4×54 scrollbar is drawn to the
  right of the player's main-inventory grid; it responds to click/drag. The mouse wheel is not
  intercepted there.

- `BackpackMenu` 使用 `BASE_WIDTH=199`、`MAIN_X_OFFSET=23`、`HEIGHT=166`；没有右翼，也没有独立滑轨。
- 左侧面板最多 8 个模块槽。代码为每个启用槽在 `(3, 3+20×i)` 绘制 `module_slot.png`，物品槽在
  `(4, 4+20×i)`。
- 底板已包含静态槽位凹槽、玩家预览底板、(121,56) 容量底板、(192,83) 滚动条轨道和合成箭头。
  代码绘制底板、模块槽框、滚动条滑块、文字、物品图标和玩家模型。
- 容量/行数文字画在 (121,56) 的 54×24 底板内；行范围按当前 27 行窗口计算。
- 底板没有专门的配方书按钮区，因此配方书按钮画在 (176,58)（20×18）。打开配方书时，199px 界面
  被移到 147px 配方书右侧；自定义定位公式在 GUI 宽度至少 379 时避免两者重叠。
- `BackpackScreen` 实现 `RecipeUpdateListener`，接入原版 `RecipeBookComponent`。菜单继承
  `RecipeBookMenu<CraftingContainer>`；自动放置从快捷栏、副手/护甲和完整体积背包取材料。
- 滚动条轨道高 54，滑块高 12–54，使用三段式 `scrollbar_slider.png`。
- 创造模式保留原版创造界面。其 INVENTORY 标签的玩家物品栏区域由玩家的 `inventoryMenu` 支撑，
  两端都把主槽替换为体积视窗槽。鼠标滚轮滚动体积行，“摧毁物品”槽通过专用数据包清空整个体积
  背包。
- 普通容器界面一次显示 27 行体积条目，并在玩家主背包格右侧绘制 4×54 滚动条；它响应点击/
  拖动，不拦截鼠标滚轮。

## 6. Current status and known limits / 当前状态与已知限制

- Art assets are received and integrated: the base is the owner-edited 199×166 template, the
  module/scrollbar textures are in place, and the five 16×16 item icons are the approved
  prototypes.
- Implemented and checked in the 1.20.1 development client: survival E-screen, module
  installation, capacity/range text, scrollbar, recipe book, the creative inventory viewport,
  the container viewport scrollbar and the advanced-tooltip volume display. See
  `docs/screenshots/`.
- Creative mode keeps the vanilla item picker. Only the INVENTORY tab's player area uses the
  volume viewport; it has no on-screen capacity/row indicator and no scrollbar (mouse wheel
  scrolls the rows).
- Vanilla recipe books on ordinary container screens (including the 3×3 crafting table) do not
  treat volume-inventory items as available ingredients. The custom E-screen's recipe book
  does. Its craftability display only sees the currently visible 27 volume rows, while server
  auto-placement uses the complete volume inventory.
- Vanilla `/clear` does not clear the mod's volume inventory or installed modules; use the
  E-screen, the creative destroy slot (for the volume inventory) or take items manually.
  Installed module bags are kept by the creative destroy slot.
- Curios/accessory compatibility, Mouse Tweaks/JEI compatibility and further modded-container
  testing remain optional or untested.

- 美术资源已收到并接入：底板为用户修改的 199×166 模板，模块槽/滚动条贴图已就位，五个 16×16
  物品图标为已确认的原型。
- 已在 1.20.1 开发客户端验证：生存 E 键界面、模块安装、容量/行数读数、滚动条、配方书、创造
  模式物品栏视窗、容器视窗滚动条和高级提示框体积显示。截图见 `docs/screenshots/`。
- 创造模式保留原版选物品界面。只有 INVENTORY 标签的玩家区域使用体积视窗；该视窗没有屏幕内
  容量/行数读数，也没有滚动条（用鼠标滚轮滚动行）。
- 普通容器界面（包括 3×3 工作台）上的原版配方书不会把体积背包中的物品算作可用材料；自定义
  E 键界面的配方书会。自定义界面的配方书可合成性显示只看当前可见的 27 行，而服务端自动放置
  会使用完整体积背包。
- 原版 `/clear` 不会清空本模组的体积背包或已安装模块；请使用 E 键界面、创造模式“摧毁物品”
  槽（清空体积背包）或手动取出。创造模式“摧毁物品”槽会保留已安装的模块包。
- Curios/饰品栏兼容、Mouse Tweaks/JEI 兼容以及更多模组容器测试仍是可选或未测试项。
