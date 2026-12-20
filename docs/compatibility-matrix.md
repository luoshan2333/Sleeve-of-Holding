# Compatibility matrix / 兼容矩阵

Status legend / 状态说明:

- **Passed / 通过** — verified in this development environment.
- **Partial / 部分通过** — implemented, or verified only through a simulated path.
- **Pending / 待测** — not yet tested.
- **Not implemented / 未实现** — known missing feature.

- **通过** — 已在当前开发环境验证。
- **部分通过** — 已实现，或仅通过模拟路径验证。
- **待测** — 尚未测试。
- **未实现** — 已知缺失功能。

| Area / 范围 | Status / 状态 | EN notes | 中文说明 |
|---|---|---|---|
| Minecraft 1.20.1 + Forge 47.4.28 + Java 17 | Passed / 通过 | Compiled and run in the development environment. | 已在开发环境编译并运行。 |
| Dedicated server startup | Passed / 通过 | Development server reached `Done`. | 开发服务端启动到达 `Done`。 |
| Singleplayer / integrated server | Passed / 通过 | Development client loaded a quick-play world. | 开发客户端加载了快速游玩世界。 |
| Multiplayer server | Pending / 待测 | No multiplayer session tested. | 尚未测试多人会话。 |
| Survival E-screen | Passed / 通过 | Opened, rendered with the new layout and synchronized header data. | 使用新布局打开、渲染并同步头部数据。 |
| Scrollbar click and clamping | Passed / 通过 | Real track click moved to `10-36/36`; server clamping was tested earlier with hooks. | 真实点击轨道后变为 `10-36/36`；服务端限制之前用钩子验证。 |
| Scrollbar drag | Pending / 待测 | Click-to-position is tested; holding and dragging was not separately exercised. | 已测点击定位；未单独测试按住拖动。 |
| Simulated click insertion into volume | Passed / 通过 | 64 iron ingots moved to an empty row; no item loss. | 64 个铁锭移入空行，没有物品丢失。 |
| Module install through UI | Passed / 通过 | Small Pouch drag installed; capacity 128→144 L. | 拖动小皮包安装成功；容量 128→144 L。 |
| Module removal through UI | Pending / 待测 | Capacity guards exist; end-to-end removal not exercised this round. | 容量保护已实现，本轮未完整测试移除。 |
| Pickup redirection | Pending / 待测 | Not covered by an item-entity test this round. | 本轮未测试掉落物实体拾取。 |
| Hidden-slot drain | Passed / 通过 | `/give` items were drained into 36–37 volume rows. | `/give` 物品被转移到 36–37 条体积条目。 |
| Crafting-table container viewport | Passed / 通过 | Player main-inventory area displayed volume rows. | 玩家主背包区域显示体积条目。 |
| Chest / furnace / anvil / villager / horse containers | Pending / 待测 | Same generic slot replacement path. | 使用同一套通用槽位替换路径。 |
| Modded container menus | Pending / 待测 | Depends on Forge's container-open event. | 依赖 Forge 的容器打开事件。 |
| Creative-mode viewport | Passed / 通过 | INVENTORY tab shows the volume viewport; wheel scroll, tab switching, creative-picker placement and destroy-slot clear tested. | INVENTORY 标签显示体积视窗；滚轮、切换标签、创造选物品放置和摧毁槽清空均已测。 |
| Custom E-screen recipe book | Passed / 通过 | Opens, shifts the screen, places from hotbar and from hidden volume rows. | 可打开、右移界面、从快捷栏和隐藏体积行放置。 |
| Module/bag crafting recipes | Partial / 部分通过 | Five recipe JSONs load; `/recipe give` succeeds; recipe-book placement tested; not every 3×3 bag recipe was manually crafted. | 五个配方 JSON 加载；`/recipe give` 成功；配方书放置已测；未逐一手动合成每个 3×3 包。 |
| Mouse Tweaks | Pending / 待测 | Mouse-wheel input on the custom screen is intentionally left untouched. | 自定义界面有意不处理鼠标滚轮。 |
| JEI | Pending / 待测 | Item-list overlays and ghost handling not tested. | 物品列表叠加与 ghost 处理未测试。 |
| Curios / additional inventory mods | Pending / 待测 | Not implemented or tested. | 未实现或未测试。 |
| Sorting / inventory-manager mods | Pending / 待测 | Not tested. | 未测试。 |
| GitHub Actions build | Partial / 部分通过 | Workflows are present but have not run on GitHub yet. | 工作流文件已存在，但尚未在 GitHub 运行。 |
| UI art assets | Passed / 通过 | 199×166 base, module slot, scrollbar and five 16×16 icons are integrated. | 199×166 底板、模块槽、滚动条和五个 16×16 图标已接入。 |

## Test environment / 测试环境

- Operating system: Windows 11.
- JDK: Oracle Java 17.0.12.
- Forge: 47.4.28.
- Minecraft: 1.20.1.
- Test client: Forge development client, singleplayer quick-play world.
- Latest UI checks used GUI scale 2 and 854×480 client area. Earlier checks used a different
  display/GUI scale; only screenshot pixel sizes changed.

- 操作系统：Windows 11。
- JDK：Oracle Java 17.0.12。
- Forge：47.4.28。
- Minecraft：1.20.1。
- 测试客户端：Forge 开发客户端，单人快速游玩世界。
- 最近的界面检查使用 GUI 缩放 2、854×480 客户区。更早的检查使用了不同的显示/GUI 缩放；
  只影响截图像素尺寸。

## Known compatibility risks / 已知兼容风险

1. **Generic container replacement** replaces slot objects at the same menu indices. Mods that
   perform custom slot-type checks on player inventory slots may need adjustments.
2. **Vanilla quick-move** only iterates the 27 visible viewport slots. With more than 27 volume
   rows and all visible slots full, a container quick-move cannot append a new row.
3. **Recipe books on ordinary container screens** (including the 3×3 crafting table) do not
   count volume-inventory items as available ingredients. The custom E-screen recipe book is
   integrated; its craftability display only sees the visible 27 volume rows, while server
   auto-placement uses the full volume inventory.
4. **Creative viewport** has no on-screen capacity/row indicator and no scrollbar; the mouse
   wheel scrolls the volume rows. Vanilla `/clear` does not clear the volume inventory or
   installed modules.
5. **Ordinary container viewports** have a click/drag scrollbar. The mouse wheel is not
   intercepted there, so gesture mods such as Mouse Tweaks keep their normal wheel behavior.
6. **Client/server menu identity:** a mod that opens an `AbstractContainerScreen` without the
   Forge container-open path could have unmatched slot replacement between the two sides.

1. **通用容器替换**会在相同菜单索引处替换槽位对象。对玩家背包槽做自定义类型判断的模组可能需要
   适配。
2. **原版快速移动**只遍历 27 个可见视窗槽。当体积背包超过 27 行且可见槽都满时，容器快速移动
   无法追加新行。
3. **普通容器界面上的配方书**（包括 3×3 工作台）不会把体积背包物品算作可用材料。自定义 E 键
   界面的配方书已接入；它的可合成性显示只看可见 27 行，而服务端自动放置使用完整体积背包。
4. **创造模式视窗**没有屏幕内容量/行数读数，也没有滚动条；鼠标滚轮滚动体积行。原版 `/clear`
   不会清空体积背包或已安装模块。
5. **普通容器视窗**有可点击/拖动的滚动条，但不拦截鼠标滚轮，因此 Mouse Tweaks 这类手势模组
   仍保持原有滚轮行为。
6. **客户端/服务端菜单一致性：** 如果某个模组绕过 Forge 的容器打开路径打开
   `AbstractContainerScreen`，两端可能出现槽位替换不一致。
