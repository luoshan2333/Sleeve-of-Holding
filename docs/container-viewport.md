# Container volume viewport / 容器体积视窗

Ordinary container screens (crafting table, chest, furnace, anvil, villager, horse, etc.)
replace the player's 27 main-inventory slots with normalized volume viewport slots. The
hotbar, armor, offhand, container slots and result slots are untouched. The container screen
frame itself remains vanilla; no module wings are shown there.

普通容器界面（工作台、箱子、熔炉、铁砧、村民、马等）会把玩家的 27 个主背包槽替换为统一的
体积视窗槽。快捷栏、护甲、副手、容器槽和结果槽不变。容器界面框架保持原版，不显示模块翼。

## How it is applied / 应用方式

- **Server:** when a container opens, `PlayerContainerEvent.Open` finds slots backed by the
  player's inventory at indices 9–35 and replaces them in place with `VolumeWindowSlot`
  instances. Menu indices are preserved so click packets keep addressing the same positions.
- **Client:** when the matching `AbstractContainerScreen` initializes,
  `ScreenEvent.Init.Post` performs the same replacement with a fixed 27-row client display
  window. Server slot updates populate that window. The same init pass measures the 27
  viewport slots and reserves a scrollbar just to the right of their grid.
- **Scrolling:** `ContainerScrollbarOverlay` draws the scrollbar in the container screen's
  foreground layer and handles click/drag input. A scroll request goes to the server through
  `ServerboundSetWindowPacket`; the server updates the container menu's `VolumeWindowSlot`
  window starts, sends the visible slot contents, and confirms the clamped start with
  `ClientboundContainerWindowPacket`.
- The custom E-screen (`BackpackMenu`), the vanilla player inventory screen, the creative
  `ItemPickerMenu` and spectator screens are excluded from this generic pass.
- Separately, the player's `inventoryMenu` main slots are replaced on both sides when the
  player joins/respawns/changes dimension. The creative inventory screen's INVENTORY tab wraps
  those slots, so its player-inventory area shows the volume viewport; the creative item-picker
  tabs themselves stay vanilla. Its mouse wheel scrolls the volume rows.

- **服务端：** 容器打开时，`PlayerContainerEvent.Open` 找到以玩家背包为底层容器、索引为
  9–35 的槽位，原地替换为 `VolumeWindowSlot`。菜单索引保持不变，点击数据包仍指向相同位置。
- **客户端：** 对应 `AbstractContainerScreen` 初始化时，`ScreenEvent.Init.Post` 用固定的
  27 行客户端显示窗口执行同样的替换。服务端槽位更新会填充这个窗口。同一次初始化还会测量
  27 个视窗槽，并在它们右侧预留滚动条的位置。
- **滚动：** `ContainerScrollbarOverlay` 在容器界面前景层绘制滚动条并处理点击/拖动。滚动请求
  通过 `ServerboundSetWindowPacket` 发到服务端；服务端更新容器菜单中 `VolumeWindowSlot` 的
  窗口起点，发送可见槽位内容，并用 `ClientboundContainerWindowPacket` 确认限制后的起点。
- 自定义 E 键界面（`BackpackMenu`）、原版玩家背包界面、创造模式的 `ItemPickerMenu` 和旁观界面
  不在此通用替换中。
- 另外，玩家加入/重生/切换维度时两端都会替换玩家 `inventoryMenu` 的主槽。创造模式物品栏的
  INVENTORY 标签包装这些槽位，因此其玩家物品栏区域显示体积视窗；创造模式选物品标签保持原版。
  鼠标滚轮滚动体积行。

## Rules inside the viewport / 视窗规则

- The viewport shows 27 rows at a time. A vertical scrollbar sits just to the right of the
  player's main-inventory grid; clicking or dragging it moves the window. There is no module
  wing.
- Capacity checks, partial-stack merging, row compaction and stack rules still come from
  `VolumeInventory` on the server.
- Clicking an empty visible row past the end of the list merges into partial stacks and/or
  appends a new row using the volume insertion rules. It never writes past the list end.
- The player's hotbar is still outside the volume budget.

- 视窗一次显示 27 行。玩家主背包格右侧有一个竖向滚动条；点击或拖动它移动窗口。不显示模块翼。
- 容量检查、未满堆叠合并、条目压缩和堆叠规则仍由服务端的 `VolumeInventory` 负责。
- 点击列表末尾之后的空可见行时，会按体积插入规则合并到未满堆叠和/或追加新行，不会写入列表
  末尾之外的位置。
- 快捷栏仍然不计入体积额度。

## Current limits / 当前限制

- The container scrollbar responds to click/drag. The mouse wheel is not intercepted on
  ordinary container screens (left to gesture mods such as Mouse Tweaks); the creative
  inventory tab uses the wheel instead.
- Vanilla container quick-move logic only iterates the 27 visible slots. If the volume
  inventory already has more than 27 rows and those slots are full, a normal container
  quick-move cannot append a new row. Pickup redirection and the E-screen quick-move path can
  still append rows.
- Creative mode keeps the vanilla item picker; the volume viewport only appears in the
  INVENTORY tab's player area (and creative players' ordinary container screens). That
  viewport has no on-screen capacity/row indicator and no scrollbar; the mouse wheel scrolls
  the rows. Shift-clicking the creative destroy-item slot clears the whole volume inventory
  through a dedicated packet.
- Ordinary container screens' vanilla recipe books do not treat volume-inventory items as
  available ingredients; only the custom E-screen's recipe book is integrated.
- Vanilla `/clear` does not clear the volume inventory or installed modules.
- The generic replacement relies on Forge's container-open event. A mod that opens a container
  without that event may have client/server slot mismatches; compatibility testing for this is
  still pending.

- 容器滚动条响应点击/拖动。普通容器界面不拦截鼠标滚轮（留给 Mouse Tweaks 这类手势模组）；
  创造模式物品栏标签改用鼠标滚轮。
- 原版容器的快速移动逻辑只遍历 27 个可见槽。如果体积背包已经超过 27 行且这些槽都满了，普通
  容器快速移动无法追加新行。拾取重定向和 E 键界面的快速移动路径仍可追加新行。
- 创造模式保留原版选物品界面，体积视窗只出现在 INVENTORY 标签的玩家区域（以及创造模式下
  打开普通容器时的玩家区域）。该视窗没有屏幕内容量/行数读数，也没有滚动条；鼠标滚轮滚动行。
  Shift 点击创造模式“摧毁物品”槽会通过专用数据包清空整个体积背包。
- 普通容器界面上的原版配方书不会把体积背包物品算作可用材料；只有自定义 E 键界面配方书已接入。
- 原版 `/clear` 不会清空体积背包或已安装模块。
- 通用替换依赖 Forge 的容器打开事件。如果某个模组绕过该事件打开容器，可能出现客户端/服务端
  槽位不一致；相关兼容测试尚未完成。
