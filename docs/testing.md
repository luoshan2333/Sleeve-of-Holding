# Testing / 测试

## Build and run checks / 构建与运行检查

- `./gradlew build` compiles and packages the mod JAR.
- `./gradlew runServer` starts a development dedicated server; startup is considered a smoke
  test when it reaches `Done`.
- A development client can be started with `./gradlew runClient`.
- `./gradlew runClient --args="--quickPlaySingleplayer <world>"` loads an existing singleplayer
  save directly.

- `./gradlew build` 编译并打包模组 JAR。
- `./gradlew runServer` 启动开发用专用服务端；启动日志到达 `Done` 即视为冒烟测试通过。
- 可通过 `./gradlew runClient` 启动开发客户端。
- 可用 `./gradlew runClient --args="--quickPlaySingleplayer <世界名>"` 直接加载已有单人存档。

## Verified in this round (2026-12-20) / 本轮已验证（2026-12-20）

These checks used the built development client in a singleplayer 1.20.1 world with cheats
enabled. Mouse/keyboard input was injected with a DPI-aware helper; no temporary test hooks
were added to the mod. Screenshots are in `docs/screenshots/`.
以下检查使用构建后的 1.20.1 开发客户端和开启作弊的单人世界。鼠标/键盘输入通过 DPI 感知的辅助
工具注入；模组中没有加入临时测试钩子。截图见 `docs/screenshots/`。

- **Dedicated server smoke:** with the new items/recipes present, the development server reached
  `Done`; recipe JSON files loaded without parse errors (the earlier unidentified-mapping
  warnings came from the old test world, not the new items). Repeated for the final build
  (protocol 3, including `ClientboundContainerWindowPacket`) and reached `Done` again.
- **New items and recipes:** all five items exist; `/recipe give` succeeds for
  `reinforced_leather`, `small_pouch`, `traveler_bag`, `explorer_satchel` and
  `expedition_backpack`.
- **Survival E-screen:** opens on the 199×166 single base; 2 module slots are visible in the
  left panel; capacity/range text, scrollbar and recipe-book button render correctly.
- **Module install:** dragging the Small Pouch from the hotbar into the first module slot
  changed capacity from 128 L to 144 L; its tooltip shows “容量 +16 L”.
- **Recipe book:** opens to the left of the shifted screen without overlap; clicking oak planks
  auto-placed an oak log from the hotbar and showed 4 planks in the result slot.
- **Recipe placement from the volume inventory:** with 37 volume rows (the visible 27 rows were
  named stones) and the only oak log in an unseen row, clicking the oak planks recipe placed
  that log into the 2×2 grid and produced planks. This confirms server placement uses the full
  volume inventory, not only the visible rows.
- **Scrollbar:** with 36 rows, clicking near the bottom of the 54px track changed the display to
  `10-36/36`; the slider moved to the bottom.
- **Creative inventory viewport:** the INVENTORY tab shows the volume rows. A creative-picked
  item was placed into a volume slot; the mouse wheel changed the first visible row from `r5`
  to `r14`; switching tabs and back kept the window; shift-clicking the destroy-item slot
  cleared the entire volume inventory (0 rows) while keeping the installed module.
- **Status command:** `/sleeve status` reported the expected used volume, row count and module
  slots throughout (e.g. `18.5/144 L, 37 rows`).
- **Advanced volume tooltip:** after toggling advanced tooltips with F3+H, the anvil tooltip
  showed `体积：2 L/件（来源：数据包精确物品规则）`; a 64-stone stack showed
  `体积：0.5 L/件（来源：自动估算）` and `本组体积：32 L`. The volume lines appear only while
  advanced tooltips are enabled.
- **Container viewport scrollbar:** in a chest screen with 32 volume rows, a 4×54 scrollbar
  appeared to the right of the 27-slot player-inventory grid. Clicking the bottom of the track
  moved the viewport to a later window (the visible item grid changed); the server confirmed
  the clamped window start and refreshed the slots.

- **专用服务端冒烟：** 新物品/配方存在时，开发服务端启动到达 `Done`；配方 JSON 加载无解析错误
  （之前的未识别映射警告来自旧测试世界，不是新物品）。最终构建（协议 3，包含
  `ClientboundContainerWindowPacket`）复测后再次到达 `Done`。
- **新物品与配方：** 五个物品都存在；`/recipe give` 对加固皮革、小皮包、旅行皮包、探险挎包、
  远行背包均成功。
- **生存 E 界面：** 在 199×166 单底板上正常打开；左侧面板显示 2 个模块槽；容量/行数读数、
  滚动条和配方书按钮渲染正确。
- **模块安装：** 把小皮包从快捷栏拖入第一个模块槽，容量从 128 L 变为 144 L；提示显示
  “容量 +16 L”。
- **配方书：** 打开后在界面左侧且不重叠；点击橡木木板配方可以从快捷栏放入橡木原木，结果槽
  显示 4 个木板。
- **从体积背包自动放置：** 体积背包有 37 条（可见 27 行都是命名的石头），唯一的橡木原木在
  不可见行；点击橡木木板配方仍能把该原木放入 2×2 合成格并产出木板。这说明服务端放置使用
  完整体积背包，而不是只看可见行。
- **滚动条：** 36 条时点击 54px 轨道底部，显示变为 `10-36/36`，滑块移到底部。
- **创造模式物品栏视窗：** INVENTORY 标签显示体积行；从创造选物品放入体积槽成功；滚轮把首个
  可见行从 `r5` 滚到 `r14`；切到其他标签再切回保持窗口；Shift 点击“摧毁物品”槽会清空整个
  体积背包（0 条），并保留已安装模块。
- **状态指令：** `/sleeve status` 全程报告的已用体积、条目数和模块槽符合预期（例如
  `18.5/144 L，37 条`）。
- **高级提示框体积：** 用 F3+H 打开高级提示框后，铁砧提示显示
  `体积：2 L/件（来源：数据包精确物品规则）`；64 个石头的堆叠显示
  `体积：0.5 L/件（来源：自动估算）` 和 `本组体积：32 L`。体积行只在高级提示框开启时出现。
- **容器视窗滚动条：** 箱子界面中有 32 条体积条目时，27 格玩家主背包右侧出现 4×54 滚动条。
  点击滚动条轨道底部后视窗移动到后面的条目窗口（可见物品格发生变化）；服务端确认限制后的窗口
  起点并刷新了槽位。

### Previously verified in development hooks / 之前通过开发钩子验证

The following checks used temporary, environment-gated hooks that were removed from the shipped
source. They were not repeated this round.
以下检查使用过临时的、由环境变量控制的测试钩子；钩子已从发布源码中移除，本轮没有重复测试。

- Survival E-screen server-open path; 60 test rows displayed `1-27/60`; window-start requests
  were clamped; scrollbar/capacity/range refreshed after server sync.
- A server-side simulated click moved 64 iron ingots into an empty visible volume row.
- A crafting-table screen opened through the normal server menu path displayed volume rows in
  the player's main-inventory area.

- 生存 E 界面服务端打开路径；60 条测试数据显示 `1-27/60`；窗口起点请求被正确限制；服务端同步后
  滚动条/容量/行数刷新。
- 服务端模拟点击把 64 个铁锭移入可见的空体积行。
- 通过正常服务端菜单路径打开工作台界面时，玩家主背包区域显示体积条目。

## Manual checklist / 人工检查清单

| Area / 范围 | Status / 状态 | Notes / 说明 |
|---|---|---|
| Build and package / 构建打包 | Passed / 通过 | `gradle build` succeeds; JAR contains the new assets and recipes. / `gradle build` 成功；JAR 包含新资源和配方。 |
| Dedicated server startup / 专用服务端启动 | Passed / 通过 | Reached `Done`. / 启动到达 `Done`。 |
| Survival E-screen opens / 生存 E 界面打开 | Passed / 通过 | Tested in singleplayer with the final layout. / 使用最终布局在单人世界测试。 |
| Scrollbar click and clamping / 滚动条点击与限制 | Passed / 通过 | Real click on the track moved to `10-36/36`. / 真实点击轨道后变为 `10-36/36`。 |
| Mouse drag on scrollbar / 鼠标拖动滚动条 | Pending / 待测 | Click-to-position is tested; dragging with a held button was not separately exercised. / 已测点击定位；未单独测试按住拖动。 |
| Module install through UI / 界面中安装模块 | Passed / 通过 | Small Pouch installed; capacity 128→144 L. / 小皮包装入；容量 128→144 L。 |
| Module removal through UI / 界面中卸载模块 | Pending / 待测 | Capacity guard code exists; not exercised end-to-end this round. / 容量保护代码已有，本轮未完整测试。 |
| Pickup redirection / 拾取重定向 | Pending / 待测 | Not covered by an item-entity test this round. / 本轮未用掉落物实体测试。 |
| Hidden main-slot draining / 隐藏主槽转移 | Passed / 通过 | `/give` items appeared in the volume inventory; 36–37 rows were observed. / `/give` 物品进入体积背包，观察到 36–37 条。 |
| Partial extraction and row compaction / 部分取出与条目压缩 | Pending / 待测 | Model behavior exists; exhaustive UI interaction pending. / 模型行为已有，完整界面交互待测。 |
| Death, respawn, dimension change / 死亡、重生、维度切换 | Pending / 待测 | Capability copy/drop logic exists; not retested. / 能力复制/掉落逻辑已有，未重测。 |
| Container viewport on crafting table / 工作台容器视窗 | Passed / 通过 | Tested previously. / 之前已测试。 |
| Container viewport scrollbar / 容器视窗滚动条 | Passed / 通过 | Chest screen with 32 rows; clicking the track bottom scrolled the viewport. / 32 条条目的箱子界面；点击轨道底部后视窗滚动。 |
| Advanced tooltip volume / 高级提示框体积 | Passed / 通过 | Anvil and stone tooltips show unit volume, source and stack total with F3+H. / F3+H 下铁砧和石头提示显示单件体积、来源和本组体积。 |
| Chest, furnace, anvil, villager, horse viewports / 箱子、熔炉、铁砧、村民、马视窗 | Partial / 部分通过 | Chest viewport and its scrollbar tested; furnace/anvil/villager/horse use the same generic path. / 箱子视窗及其滚动条已测；熔炉/铁砧/村民/马使用同一通用路径。 |
| Mouse drag on container scrollbar / 容器滚动条拖动 | Pending / 待测 | Click-to-position works; a held-button drag was not separately exercised. / 点击定位可用；未单独测试按住拖动。 |
| Creative-mode viewport / 创造模式视窗 | Passed / 通过 | INVENTORY tab shows volume rows; wheel scroll, tab switch, creative-picker placement and destroy-slot clear tested. / INVENTORY 标签显示体积行；滚轮、切标签、创造选物品放置和摧毁槽清空均已测。 |
| Custom E-screen recipe book / 自定义 E 键界面配方书 | Passed / 通过 | Open, shift-right, place from hotbar and from hidden volume rows tested. / 打开、右移、从快捷栏和隐藏体积行放置均已测。 |
| Module/bag crafting recipes / 升级包合成配方 | Partial / 部分通过 | Five recipe JSONs load; `/recipe give` succeeds for all; recipe-book auto-placement tested; manual 3×3 crafting of every bag not separately exercised. / 五个配方 JSON 加载；`/recipe give` 全部成功；配方书自动放置已测；未逐一试玩手动 3×3 合成每个包。 |
| UI art assets / 界面美术资源 | Passed / 通过 | 199×166 base, module slot, scrollbar and five 16×16 icons integrated. / 199×166 底板、模块槽、滚动条和五个 16×16 图标已接入。 |
| Mouse Tweaks / Mouse Tweaks 兼容 | Pending / 待测 | Mouse-wheel input on the custom screen is intentionally not intercepted. / 自定义界面有意不拦截鼠标滚轮。 |
| JEI / JEI 兼容 | Pending / 待测 | Not tested. / 未测试。 |
| Modded container menus / 模组容器菜单 | Pending / 待测 | Relies on Forge's container-open event. / 依赖 Forge 的容器打开事件。 |
| Curios / accessory slots / 饰品栏 | Pending / 待测 | Not implemented/tested. / 未实现/未测试。 |
| Multiplayer / 多人游戏 | Pending / 待测 | Only singleplayer and a dedicated-server startup were exercised. / 只测试了单人和专用服务端启动。 |
| GitHub Actions / GitHub Actions | Prepared / 已准备 | Workflow files exist; no GitHub run yet. / 工作流文件已存在，尚未在 GitHub 运行。 |

## Known verification gaps and limits / 已知验证缺口与限制

- The vanilla recipe book on ordinary container screens (including the 3×3 crafting table) does
  not count volume-inventory items as available ingredients. Only the custom E-screen's recipe
  book is integrated with the volume inventory.
- The custom E-screen recipe book's craftability display only sees the currently visible 27
  volume rows; server auto-placement uses the full volume inventory. Scrolling the volume window
  may not refresh the recipe book's stacked contents until the next inventory change.
- The creative INVENTORY tab has no on-screen capacity/row indicator and no scrollbar; use the
  mouse wheel. Ordinary container viewports do have a scrollbar, but it responds to click/drag
  only; the mouse wheel is not intercepted there. Vanilla `/clear` does not clear the volume
  inventory or installed modules.
- The recipe book's narrow-window overlay path (GUI width below 379) was not exercised.
- There is no automated test suite; the checks above are manual scripts and injected input in a
  development client.
- Real mouse dragging, item-entity pickup, death/respawn/dimension handling, multiplayer and
  third-party mod compatibility remain to be tested.

- 普通容器界面（包括 3×3 工作台）上的原版配方书不会把体积背包物品算作可用材料；只有自定义 E
  键界面配方书接入了体积背包。
- 自定义 E 界面配方书的可合成性显示只看当前可见的 27 行；服务端自动放置使用完整体积背包。
  滚动体积窗口后，配方书的材料统计可能要等到下一次背包变化才刷新。
- 创造模式 INVENTORY 标签没有屏幕内容量/行数读数，也没有滚动条；请用鼠标滚轮。普通容器视窗
  有滚动条，但只响应点击/拖动，不拦截鼠标滚轮。原版 `/clear` 不会清空体积背包或已安装模块。
- 未测试配方书的窄窗口覆盖路径（GUI 宽度小于 379）。
- 项目没有自动化测试套件；上述检查是开发客户端中的人工脚本和注入输入。
- 真实鼠标拖动、掉落物实体拾取、死亡/重生/维度处理、多人游戏和第三方模组兼容仍待测试。
