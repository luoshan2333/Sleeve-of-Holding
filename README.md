# 袖里乾坤 / Sleeve of Holding

Minecraft 1.20.1 · Forge 47.4.28 · Java 17 · v0.1.0

[中文](#中文) | [日本語](#日本語) | [English](#english)

---

## 中文

### 模组介绍

**袖里乾坤（Sleeve of Holding）** 是一个 Minecraft 1.20.1 Forge 模组：把玩家的 27 格主背包替换成一个按**总体积**限制的背包。它不再限制物品占了几格，而是限制所有堆叠的总体积；堆叠上限和合并行为保持原版。快捷栏、护甲、副手、合成格/结果和容器界面框架仍然是原版。

默认基础容量为 **128 L**。四档独立合成的皮包可以装进模块槽来增加容量；每档包的加成、配方和物品 ID 见下表。主背包内容、已安装的包和玩家数据一起保存。

> **AI 生成声明**
>
> 本模组的代码、大部分文档、图标原型以及构建/测试脚本由 AI 编程助手（DeepSeek Harness）生成或协助完成。项目所有者 **luo_shan** 提供了玩法设计、界面底板修改、物品命名和审核决策。由于实现由 AI 生成，发布或再分发前请自行检查代码、许可证和素材授权。

### 功能

- 主背包按体积计算：27 个主背包槽在服务端和客户端都被替换为体积视窗槽；快捷栏保持原版，不占体积额度。
- 自定义生存 E 键界面：199×166 单底板、模块槽、容量与行数显示、可点击/拖动滚动条，以及接入的原版配方书。
- 容器界面体积视窗：箱子、工作台、熔炉、铁砧、村民、马等原版容器界面中，玩家的主背包区域显示为 27 行体积视窗，右侧有可点击/拖动的滚动条。
- 创造模式物品栏：INVENTORY 标签显示体积视窗，鼠标滚轮滚动；Shift 点击“摧毁物品”槽会清空体积背包，但保留已安装的包。
- 高级提示框：按 **F3+H** 后，物品提示框会显示单件体积、体积来源和本组总体积。
- 游戏内文本支持英语、简体中文和日语。

### 升级包

| 物品（ID） | 容量加成 | 合成 |
|---|---|---|
| 加固皮革 (`sleeveofholding:reinforced_leather`) | — | 2 皮革 + 1 线 + 1 铁粒（无序） |
| 小皮包 (`sleeveofholding:small_pouch`) | +16 L | 4 皮革 + 1 线（3×3 十字） |
| 旅行皮包 (`sleeveofholding:traveler_bag`) | +32 L | 4 皮革 + 1 加固皮革（十字） |
| 探险挎包 (`sleeveofholding:explorer_satchel`) | +64 L | 4 加固皮革 + 1 线（十字） |
| 远行背包 (`sleeveofholding:expedition_backpack`) | +128 L | 4 加固皮革 + 1 铁锭（十字） |

把包拖进 E 键界面左侧的模块槽即可增加容量；空槽不加容量。移除已安装的包时，如果容量会低于当前已用体积，操作会被拒绝。安装的包本身不占体积；散放在主背包里的包照常计算体积。更详细的配方说明见 `docs/module-recipes.md`。

### 安装

- 需要 Minecraft **1.20.1**、Forge **47.x**（测试版本 47.4.28）和 **Java 17**。
- 从 GitHub Releases（或发布后的 CurseForge 页面）下载 `sleeveofholding-<version>.jar`，放进游戏的 `mods` 文件夹。多人游戏中，客户端和服务端都需要安装。
- 常规 JAR 已包含全部资源，不需要额外依赖；不要使用源码包或开发环境生成的额外 JAR。

### 使用

- 生存模式下按 **E** 打开自定义界面。左侧是模块槽；把升级包拖进模块槽后，容量读数会立即更新。
- 界面右侧的滚动条可以点击定位或按住拖动；自定义界面中的鼠标滚轮有意不拦截，留给 Mouse Tweaks 这类手势模组。
- 点击界面中的配方书按钮可以打开原版配方书；配方书自动放置会从快捷栏、副手/护甲和完整体积背包中取材料。
- 在普通容器界面中，玩家主背包区域同样显示体积视窗；点击或拖动右侧滚动条可以查看第 28 行之后的条目。快捷栏、护甲、副手和容器本身的槽位不受影响。
- 打开创造模式物品栏后，切到 **INVENTORY** 标签；滚轮可以滚动体积行，Shift 点击“摧毁物品”槽清空体积背包并保留已安装的包。
- 按 **F3+H** 切换高级提示框。开启后，物品提示框会显示形如“体积：0.5 L/件（来源：自动估算）”和“本组体积：32 L”的行。`/sleeve volume get` 也会显示当前手持物品的体积与来源。
- 打开 E 键界面或容器界面后，`/sleeve status` 可以查看已用体积、总容量、条目数和模块槽数量。

### 指令

指令根为 `/sleeve`。`<liters>` 必须在 **0.001 到 1,000,000** 之间。`status`、`volume get`、`volume global`、`volume stack` 都需要玩家上下文：请在游戏内由玩家执行，并确保主手持有物品（`status` 只要求是玩家）。

| 指令 | 权限 | 说明 |
|---|---|---|
| `/sleeve status` | 玩家 | 显示当前已用体积 / 总容量、条目数和模块槽数量。 |
| `/sleeve volume get` | 玩家 | 显示主手物品的最终单件体积和来源。 |
| `/sleeve volume global set <liters>` | OP 等级 2 | 按主手物品的注册物品 ID 设置全局覆盖；所有 NBT 变体共享该体积。 |
| `/sleeve volume global clear` | OP 等级 2 | 移除主手物品 ID 的全局覆盖。 |
| `/sleeve volume stack set <liters>` | OP 等级 2 | 通过物品 NBT 只覆盖主手中的这一组。 |
| `/sleeve volume stack clear` | OP 等级 2 | 移除主手这一组的 NBT 覆盖。 |

```text
/sleeve status
/sleeve volume get
/sleeve volume global set 0.25
/sleeve volume global clear
/sleeve volume stack set 0.05
/sleeve volume stack clear
```

### 配置与数据修改

#### 1. 通用配置

文件：游戏目录下的 `config/sleeveofholding-common.toml`（专用服务器为服务器启动目录下的同名文件）。

```toml
# Base main-inventory capacity in liters.
baseCapacityLiters = 128.0
# Number of active capacity-module slots (0-8).
moduleSlots = 2
```

| 配置项 | 范围 | 默认值 | 说明 |
|---|---|---|---|
| `baseCapacityLiters` | 0.001–1,000,000.0 | `128.0` | 主背包基础容量，单位升。降低容量不会删除已有物品，但可能让你暂时处于超容量状态，直到取出物品。 |
| `moduleSlots` | 0–8 | `2` | 启用的模块槽数量。调低后，位于禁用槽位中的包会在下次玩家登录时退回体积背包；放不下的部分会掉落在玩家脚边。 |

编辑后重启游戏/服务器。四档包的 +16/+32/+64/+128 L 加成固定在物品代码中，不在这个通用配置文件里。

#### 2. 体积规则（数据包）

在数据包中放置 `data/<命名空间>/volume_rules/<文件名>.json`，可以用精确物品规则或标签规则设置单件体积。模组内置的默认规则在 `data/sleeveofholding/volume_rules/base.json`。规则修改后执行 `/reload` 生效。

```json
{
  "rules": [
    { "item": "minecraft:apple", "volume_l": 0.01 },
    { "tag": "forge:ingots", "volume_l": 0.25, "priority": 100 }
  ]
}
```

精确物品规则优先于标签规则；标签规则按 `priority` 从高到低匹配。数据包修改的是物品体积，不是包的容量加成。字段和自动估算表的完整说明见 `docs/volume-rules.md`。

#### 3. 全局物品 ID 覆盖

`/sleeve volume global set <liters>` 会写入 `config/sleeveofholding/volume_overrides.json`。文件格式如下，数值单位为升：

```json
{
  "overrides": {
    "minecraft:stone": 0.25
  }
}
```

全局覆盖只按物品 ID 匹配，刻意忽略 NBT。也可以手动编辑该文件，但需要在重启游戏/服务器后才会重新加载；临时调整更推荐使用指令。

#### 4. 单组覆盖

`/sleeve volume stack set <liters>` 把覆盖值写进主手物品堆叠的 NBT，只影响这一组。`/sleeve volume stack clear` 会移除它，让这组物品重新使用全局或数据包规则。

### 开发者

- Minecraft **1.20.1**，Forge **47.4.28**，Java **17**，ForgeGradle **6.x**，官方映射（official mappings）。
- 仓库根目录是 `forge-1.20.1-47.4.28-mdk`（不是上一层的 `背包优化` 文件夹）。
- 构建：

```bash
# Linux / macOS
./gradlew build
# Windows
gradlew.bat build
```

产物位于 `build/libs/`，例如 `build/libs/sleeveofholding-0.1.0.jar`。`build/`、`run/`、`.gradle/`、`.idea/`、日志和编译产物不应提交到 Git；发布的 JAR 由 GitHub Releases 提供。

- 本地运行：`./gradlew runClient` 和 `./gradlew runServer`。客户端和服务端同时以开发模式运行时不要共用同一个 `run` 目录，否则日志和世界文件会冲突。
- 代码在 `src/main/java/com/sleeveofholding/`；资源在 `src/main/resources/assets/sleeveofholding/` 和 `data/`；玩家文档、截图和美术源文件在 `docs/` 与 `art-source/`。
- 玩家文本在 `en_us.json`、`zh_cn.json` 和 `ja_jp.json` 中；Java 标识符保持英文，Javadoc/注释采用英文在前、中文在后的双语风格。
- GitHub Actions：`.github/workflows/build.yml` 在 push 和 PR 时构建并上传 JAR 工件；`.github/workflows/release.yml` 在推送 `v*` 标签时创建 Release 并附加 `build/libs/*.jar`。玩家应从 Releases 页面下载 JAR，而不是从源码树中找编译文件。
- 本项目采用 **MIT 许可证**；仓库根目录的 [LICENSE](LICENSE) 是完整条款，`LICENSE.txt` 保留模板自带的 Forge/MCP 声明。`mods.toml` 的许可证字段由 `gradle.properties` 的 `mod_license=MIT` 生成。

### 许可证

本项目采用 **MIT 许可证**（Copyright © 2026 luo_shan）。完整条款见仓库根目录 [LICENSE](LICENSE)。`LICENSE.txt` 是 Minecraft Forge/MCP 模板声明，保留不变。

### 已知限制

- 普通容器界面上的原版配方书不会把体积背包物品算作可用材料；只有自定义 E 键界面的配方书已接入。
- 自定义 E 键界面配方书的可合成性显示只看当前可见的 27 行；服务端自动放置使用完整体积背包。
- 创造模式 INVENTORY 标签没有屏幕内容量/行数读数和可见滚动条，使用鼠标滚轮；普通容器视窗的滚动条只响应点击/拖动，不拦截鼠标滚轮。
- 原版 `/clear` 不会清空体积背包或已安装的模块。
- Curios/饰品栏接入、Mouse Tweaks/JEI 兼容、模组容器和多人游戏兼容测试尚未完成。

---

## 日本語

### モッドの概要

**袖里乾坤（Sleeve of Holding）** は Minecraft 1.20.1 用 Forge モッドです。プレイヤーの 27 スロットのメインインベントリを、固定スロット数ではなく**合計体積**で制限するインベントリに置き換えます。スタック上限や結合挙動はバニラのままです。ホットバー、防具、オフハンド、クラフトグリッド/結果、コンテナ画面の枠はバニラです。

基本容量は **128 L** です。4 種類の独立してクラフトできる革のバッグをモジュールスロットに装着すると容量を増やせます。各バッグの容量ボーナス、レシピ、アイテム ID は下表のとおりです。メインインベントリの中身、装着したバッグ、プレイヤーデータは一緒に保存されます。

> **AI 生成に関する声明**
>
> 本 MOD のコード、ドキュメントの大部分、アイコンの原案、ビルド/テスト用スクリプトは、AI コーディングアシスタント（DeepSeek Harness）によって生成または支援されました。プロジェクト所有者 **luo_shan** がゲームプレイの設計、UI ベース画像の編集、アイテム名、レビューと最終判断を担当しています。実装は AI 生成であるため、公開や再配布の前にコード、ライセンス、素材の権利を確認してください。

### 機能

- メインインベントリを体積ベースで管理：27 個のメインインベントリスロットがクライアントとサーバーの両方で体積ビューポートのスロットに置き換わります。ホットバーはバニラのままです。
- サバイバル用の専用 E 画面：199×166 の単一ベース、モジュールスロット、容量/行数表示、クリック/ドラッグできるスクロールバー、統合されたバニラのレシピブック。
- コンテナ画面の体積ビューポート：チェスト、クラフトテーブル、かまど、金床、村人、馬などのバニラのコンテナ画面で、プレイヤーのメインインベントリが 27 行の体積ビューポートとして表示され、右側にクリック/ドラッグできるスクロールバーがあります。
- クリエイティブインベントリ：INVENTORY タブが体積ビューポートになり、マウスホイールでスクロールできます。破壊スロットを Shift クリックすると体積インベントリが空になりますが、装着したバッグは保持されます。
- 高級ツールチップ：**F3+H** を押すと、アイテムの単体体積、体積のソース、スタック全体の体積が表示されます。
- ゲーム内テキストは英語、簡体字中国語、日本語に対応しています。

### アップグレードバッグ

| アイテム（ID） | 容量ボーナス | レシピ |
|---|---|---|
| 補強された革 (`sleeveofholding:reinforced_leather`) | — | 革 2 + 糸 1 + 鉄粒 1（無形） |
| 小さなポーチ (`sleeveofholding:small_pouch`) | +16 L | 革 4 + 糸 1（3×3 の十字） |
| 旅人のバッグ (`sleeveofholding:traveler_bag`) | +32 L | 革 4 + 補強された革 1（十字） |
| 探検家のサッチェル (`sleeveofholding:explorer_satchel`) | +64 L | 補強された革 4 + 糸 1（十字） |
| 遠征用バックパック (`sleeveofholding:expedition_backpack`) | +128 L | 補強された革 4 + 鉄インゴット 1（十字） |

バッグを E 画面左側のモジュールスロットにドラッグすると容量が増えます。空のスロットは容量を増やしません。装着済みバッグを取り外すと容量が現在の使用量を下回る場合は、取り外しが拒否されます。装着したバッグ自体は体積を消費しませんが、インベントリ内に置いたバッグは通常どおり体積を消費します。レシピの詳細は `docs/module-recipes.md` を参照してください。

### インストール

- Minecraft **1.20.1**、Forge **47.x**（47.4.28 でテスト）、**Java 17** が必要です。
- GitHub Releases（または公開後の CurseForge ページ）から `sleeveofholding-<version>.jar` をダウンロードし、ゲームの `mods` フォルダーに入れます。マルチプレイではクライアントとサーバーの両方に必要です。
- 通常の JAR にはすべてのリソースが含まれています。追加の依存関係はありません。ソースパッケージや開発用の追加 JAR は使わないでください。

### 使い方

- サバイバルで **E** を押すと専用画面が開きます。左側のモジュールスロットにバッグをドラッグすると、容量表示がすぐに更新されます。
- 画面右側のスクロールバーはクリックで位置指定、または押したままドラッグできます。専用画面ではマウスホイールを意図的に奪わず、Mouse Tweaks などのジェスチャーモッドに任せています。
- 画面内のレシピブックボタンを押すとバニラのレシピブックが開きます。自動配置はホットバー、オフハンド/防具、体積インベントリ全体から材料を探します。
- 通常のコンテナ画面でも、プレイヤーのメインインベントリ部分が体積ビューポートになります。右側のスクロールバーをクリックまたはドラッグすると 28 行目以降も表示できます。ホットバー、防具、オフハンド、コンテナ自体のスロットは影響を受けません。
- クリエイティブインベントリを開いて **INVENTORY** タブに切り替えると、ホイールで体積行をスクロールできます。破壊スロットを Shift クリックすると体積インベントリが空になり、装着したバッグは残ります。
- **F3+H** で高級ツールチップを切り替えられます。有効にすると「体積：0.5 L/個（ソース：自動推定）」「スタック体積：32 L」のような行が表示されます。`/sleeve volume get` でもメインハンドのアイテムの体積とソースを確認できます。
- E 画面やコンテナ画面を開いた状態で `/sleeve status` を実行すると、使用体積、合計容量、行数、モジュールスロット数を確認できます。

### コマンド

コマンドルートは `/sleeve` です。`<liters>` は **0.001～1,000,000** の範囲で指定します。`status`、`volume get`、`volume global`、`volume stack` はプレイヤーとして実行する必要があります。`volume get` と各 set/clear はメインハンドにアイテムを持って実行してください。

| コマンド | 権限 | 説明 |
|---|---|---|
| `/sleeve status` | プレイヤー | 使用体積 / 合計容量、行数、モジュールスロット数を表示します。 |
| `/sleeve volume get` | プレイヤー | メインハンドのアイテムの最終単体体積とソースを表示します。 |
| `/sleeve volume global set <liters>` | OP レベル 2 | メインハンドのアイテム ID にグローバル上書きを設定します。同じアイテム ID のすべての NBT バリエーションに適用されます。 |
| `/sleeve volume global clear` | OP レベル 2 | メインハンドのアイテム ID のグローバル上書きを削除します。 |
| `/sleeve volume stack set <liters>` | OP レベル 2 | メインハンドのこのスタックだけを NBT で上書きします。 |
| `/sleeve volume stack clear` | OP レベル 2 | メインハンドのこのスタックの NBT 上書きを削除します。 |

```text
/sleeve status
/sleeve volume get
/sleeve volume global set 0.25
/sleeve volume global clear
/sleeve volume stack set 0.05
/sleeve volume stack clear
```

### 設定とデータの変更

#### 1. 共通設定

ファイル：ゲームディレクトリの `config/sleeveofholding-common.toml`（専用サーバーではサーバー起動ディレクトリ内の同じパス）。

```toml
# Base main-inventory capacity in liters.
baseCapacityLiters = 128.0
# Number of active capacity-module slots (0-8).
moduleSlots = 2
```

| 設定項目 | 範囲 | 既定値 | 説明 |
|---|---|---|---|
| `baseCapacityLiters` | 0.001～1,000,000.0 | `128.0` | メインインベントリの基本容量（L）。容量を下げても既存のアイテムは削除されませんが、アイテムを取り出すまで容量超過の状態になることがあります。 |
| `moduleSlots` | 0～8 | `2` | 有効なモジュールスロット数。減らした場合、無効になったスロットのバッグは次回ログイン時にプレイヤーの体積インベントリへ戻されます（入り切らない分は足元にドロップされます）。 |

編集後はゲーム/サーバーを再起動してください。4 種類のバッグの +16/+32/+64/+128 L ボーナスはアイテムコードに固定されており、この共通設定では変更できません。

#### 2. 体積ルール（データパック）

データパックに `data/<namespace>/volume_rules/<file>.json` を置くと、アイテム ID またはタグで単体体積を設定できます。組み込みの既定ルールは `data/sleeveofholding/volume_rules/base.json` です。変更後は `/reload` で反映されます。

```json
{
  "rules": [
    { "item": "minecraft:apple", "volume_l": 0.01 },
    { "tag": "forge:ingots", "volume_l": 0.25, "priority": 100 }
  ]
}
```

アイテム ID の完全一致ルールはタグルールより優先されます。タグルールは `priority` の高い順に適用されます。データパックで変更できるのはアイテムの体積で、バッグの容量ボーナスではありません。フィールドと自動推定表の詳細は `docs/volume-rules.md` を参照してください。

#### 3. グローバルアイテム ID 上書き

`/sleeve volume global set <liters>` は `config/sleeveofholding/volume_overrides.json` に書き込みます。値の単位は L です。

```json
{
  "overrides": {
    "minecraft:stone": 0.25
  }
}
```

グローバル上書きはアイテム ID のみで照合し、NBT を意図的に無視します。ファイルを手動で編集する場合はゲーム/サーバーの再起動後に再読み込みされます。一時的な調整にはコマンドを使うのがおすすめです。

#### 4. スタック単位の上書き

`/sleeve volume stack set <liters>` はメインハンドのスタックの NBT に上書き値を書き込み、そのスタックだけに適用します。`/sleeve volume stack clear` で削除すると、グローバル上書きまたはデータパックのルールが再び使われます。

### 開発者向け

- Minecraft **1.20.1**、Forge **47.4.28**、Java **17**、ForgeGradle **6.x**、official mappings。
- リポジトリのルートは `forge-1.20.1-47.4.28-mdk` です（親フォルダーの `背包优化` ではありません）。
- ビルド：

```bash
# Linux / macOS
./gradlew build
# Windows
gradlew.bat build
```

出力は `build/libs/`（例：`build/libs/sleeveofholding-0.1.0.jar`）。`build/`、`run/`、`.gradle/`、`.idea/`、ログ、コンパイル済み JAR は Git にコミットしないでください。配布用 JAR は GitHub Releases で公開します。

- ローカル実行：`./gradlew runClient`、`./gradlew runServer`。クライアントとサーバーを同時に開発モードで動かす場合、同じ `run` ディレクトリを共有しないでください（ログやワールドが衝突します）。
- コードは `src/main/java/com/sleeveofholding/`、リソースは `src/main/resources/assets/sleeveofholding/` と `data/`、プレイヤー向けドキュメント・スクリーンショット・アートソースは `docs/` と `art-source/` にあります。
- プレイヤー向けテキストは `en_us.json`、`zh_cn.json`、`ja_jp.json`。Java の識別子は英語のまま、Javadoc/コメントは英語→中国語のバイリンガル方針です。
- GitHub Actions：`.github/workflows/build.yml` は push/PR でビルドして JAR をアーティファクトとしてアップロードし、`.github/workflows/release.yml` は `v*` タグの push で Release を作成して `build/libs/*.jar` を添付します。プレイヤーはソースツリーではなく Releases ページから JAR をダウンロードしてください。
- 本プロジェクトは **MIT ライセンス** です。リポジトリルートの [LICENSE](LICENSE) に全文があり、`LICENSE.txt` にはテンプレートの Forge/MCP 声明が残っています。`mods.toml` のライセンス欄は `gradle.properties` の `mod_license=MIT` から生成されます。

### ライセンス

本プロジェクトは **MIT ライセンス**（Copyright © 2026 luo_shan）です。全文はリポジトリルートの [LICENSE](LICENSE) を参照してください。`LICENSE.txt` は Minecraft Forge/MCP テンプレートの声明で、そのまま保持しています。

### 既知の制限

- 通常のコンテナ画面上のバニラのレシピブックは、体積インベントリ内のアイテムを利用可能な材料として扱いません。専用 E 画面のレシピブックのみ統合されています。
- 専用 E 画面のレシピブックのクラフト可能表示は、現在見えている 27 行だけを参照します。サーバーの自動配置は体積インベントリ全体を使います。
- クリエイティブの INVENTORY タブには容量/行数の画面表示も表示スクロールバーもありません（ホイールでスクロール）。通常のコンテナビューポートのスクロールバーはクリック/ドラッグのみで、マウスホイールを奪いません。
- バニラの `/clear` では体積インベントリや装着済みバッグは消えません。
- Curios/アクセサリ、Mouse Tweaks/JEI、MOD 製コンテナ、マルチプレイの互換性テストは未完了です。

---

## English

### Overview

**Sleeve of Holding** is a Minecraft 1.20.1 Forge mod that replaces the player's fixed 27-slot main inventory with an inventory limited by **total volume**. Instead of a slot count, the total volume of the stored stacks is limited; vanilla stack sizes and merging are preserved. The hotbar, armor, offhand, crafting grid/result and container-screen frames stay vanilla.

The default base capacity is **128 L**. Four independently craftable leather bags can be installed in module slots to add capacity. Their bonuses, recipes and item IDs are listed below. Main-inventory contents, installed bags and player data are saved together.

> **AI-generated statement**
>
> This mod's implementation, most of its documentation, icon prototypes and build/test scripts were generated or assisted by an AI coding agent (DeepSeek Harness). The project owner, **luo_shan**, supplied the gameplay design, the edited UI base, item names and review decisions. Because the implementation is AI-generated, review the code, license and asset rights before publishing or redistributing.

### Features

- Volume-based main inventory: the 27 main-inventory slots are replaced with volume-viewport slots on both server and client. The hotbar stays vanilla and is outside the volume budget.
- Custom survival E-screen: a 199×166 single base with module slots, capacity/row readouts, a click/drag scrollbar and the integrated vanilla recipe book.
- Container-screen viewports: in vanilla container screens such as chests, crafting tables, furnaces, anvils, villagers and horses, the player's main-inventory area becomes a 27-row volume viewport with a click/drag scrollbar.
- Creative inventory: the INVENTORY tab shows the volume viewport and scrolls with the mouse wheel; shift-clicking the destroy-item slot clears the volume inventory while keeping installed bags.
- Advanced tooltips: after pressing **F3+H**, item tooltips show unit volume, its source and the stack's total volume.
- In-game text in English, Simplified Chinese and Japanese.

### Upgrade bags

| Item (ID) | Capacity bonus | Recipe |
|---|---|---|
| Reinforced Leather (`sleeveofholding:reinforced_leather`) | — | 2 leather + 1 string + 1 iron nugget (shapeless) |
| Small Pouch (`sleeveofholding:small_pouch`) | +16 L | 4 leather + 1 string (3×3 cross) |
| Traveler's Bag (`sleeveofholding:traveler_bag`) | +32 L | 4 leather + 1 reinforced leather (cross) |
| Explorer's Satchel (`sleeveofholding:explorer_satchel`) | +64 L | 4 reinforced leather + 1 string (cross) |
| Expedition Backpack (`sleeveofholding:expedition_backpack`) | +128 L | 4 reinforced leather + 1 iron ingot (cross) |

Drag a bag into a module slot on the left side of the E-screen to add capacity. Empty slots add nothing. Removing an installed bag is rejected if the resulting capacity would fall below the volume in use. Installed bags do not consume volume; loose bags in the main inventory do. See `docs/module-recipes.md` for the detailed recipe notes.

### Installation

- Requires Minecraft **1.20.1**, Forge **47.x** (tested with 47.4.28) and **Java 17**.
- Download `sleeveofholding-<version>.jar` from GitHub Releases (or the CurseForge page once published) and put it in the game's `mods` folder. For multiplayer, install it on both client and server.
- The normal JAR contains all resources and has no extra dependencies. Do not use a sources package or extra development-environment JAR.

### Usage

- In survival, press **E** to open the custom screen. Drag an upgrade bag into a module slot; the capacity readout updates immediately.
- The scrollbar on the right side of the screen supports click-to-position and click-drag. Mouse-wheel input on the custom screen is intentionally left to gesture mods such as Mouse Tweaks.
- Click the recipe-book button to open the vanilla recipe book. Auto-placement draws ingredients from the hotbar, offhand/armor and the full volume inventory.
- In ordinary container screens, the player's main-inventory area is also a volume viewport. Click or drag its scrollbar to reach rows beyond 27. The hotbar, armor, offhand and the container's own slots are unaffected.
- In the creative inventory, switch to the **INVENTORY** tab; the mouse wheel scrolls the rows. Shift-clicking the destroy-item slot clears the volume inventory and keeps installed bags.
- Press **F3+H** to toggle advanced tooltips. When enabled, tooltips add lines such as `体积：0.5 L/件（来源：自动估算）` and `本组体积：32 L`. `/sleeve volume get` also reports the held item's volume and source.
- With the E-screen or a container screen open, `/sleeve status` reports used volume, total capacity, row count and module slots.

### Commands

The command root is `/sleeve`. `<liters>` must be between **0.001 and 1,000,000**. `status`, `volume get`, `volume global` and `volume stack` require a player context: run them in-game as a player, with an item in the main hand for the volume get/set/clear commands (`status` only requires a player).

| Command | Permission | Purpose |
|---|---|---|
| `/sleeve status` | Player | Show current used volume / total capacity, row count and module slots. |
| `/sleeve volume get` | Player | Show the main-hand item's effective unit volume and source. |
| `/sleeve volume global set <liters>` | OP level 2 | Set a global override for the main-hand item's registered item ID; all NBT variants share it. |
| `/sleeve volume global clear` | OP level 2 | Remove the main-hand item ID's global override. |
| `/sleeve volume stack set <liters>` | OP level 2 | Override only the held stack via its NBT. |
| `/sleeve volume stack clear` | OP level 2 | Remove the held stack's NBT override. |

```text
/sleeve status
/sleeve volume get
/sleeve volume global set 0.25
/sleeve volume global clear
/sleeve volume stack set 0.05
/sleeve volume stack clear
```

### Configuration and data

#### 1. Common config

Path: `config/sleeveofholding-common.toml` in the game directory (the same path under a dedicated server's root directory).

```toml
# Base main-inventory capacity in liters.
baseCapacityLiters = 128.0
# Number of active capacity-module slots (0-8).
moduleSlots = 2
```

| Option | Range | Default | Meaning |
|---|---|---|---|
| `baseCapacityLiters` | 0.001–1,000,000.0 | `128.0` | Base capacity in liters. Lowering it does not delete items, but you may be over capacity until you remove items. |
| `moduleSlots` | 0–8 | `2` | Number of active module slots. If lowered, bags in disabled slots are returned to the player's volume inventory on the next login (any overflow is dropped at the player's feet). |

Restart the game/server after editing. The +16/+32/+64/+128 L bag bonuses are fixed in item code and are not part of this common config.

#### 2. Volume rules (data packs)

Place `data/<namespace>/volume_rules/<file>.json` in a data pack to set unit volumes by exact item ID or tag. The built-in default rules are in `data/sleeveofholding/volume_rules/base.json`. Run `/reload` after changing rules.

```json
{
  "rules": [
    { "item": "minecraft:apple", "volume_l": 0.01 },
    { "tag": "forge:ingots", "volume_l": 0.25, "priority": 100 }
  ]
}
```

Exact item rules outrank tag rules; tag rules are matched by descending `priority`. Data packs change item volumes, not bag capacity bonuses. See `docs/volume-rules.md` for fields and the auto-estimation table.

#### 3. Global item-ID overrides

`/sleeve volume global set <liters>` writes `config/sleeveofholding/volume_overrides.json`. Values are in liters:

```json
{
  "overrides": {
    "minecraft:stone": 0.25
  }
}
```

Global overrides match only the registered item ID and intentionally ignore NBT. You can edit the file manually, but it is reloaded only after restarting the game/server; commands are preferred for temporary changes.

#### 4. Per-stack overrides

`/sleeve volume stack set <liters>` writes the override into the held stack's NBT and affects only that stack. `/sleeve volume stack clear` removes it so the stack uses global or data-pack rules again.

### For developers

- Minecraft **1.20.1**, Forge **47.4.28**, Java **17**, ForgeGradle **6.x**, official mappings.
- The repository root is `forge-1.20.1-47.4.28-mdk` (not the parent `背包优化` folder).
- Build:

```bash
# Linux / macOS
./gradlew build
# Windows
gradlew.bat build
```

The output is in `build/libs/`, for example `build/libs/sleeveofholding-0.1.0.jar`. Do not commit `build/`, `run/`, `.gradle/`, `.idea/`, logs or compiled JARs; the release JAR is distributed through GitHub Releases.

- Local runs: `./gradlew runClient` and `./gradlew runServer`. Do not share one `run` directory between a development client and server (logs and worlds conflict).
- Code is under `src/main/java/com/sleeveofholding/`; resources are under `src/main/resources/assets/sleeveofholding/` and `data/`; player-facing docs, screenshots and art sources are under `docs/` and `art-source/`.
- Player text lives in `en_us.json`, `zh_cn.json` and `ja_jp.json`. Java identifiers stay English; Javadoc/comments follow an English-first, Chinese-second policy.
- GitHub Actions: `.github/workflows/build.yml` builds and uploads a JAR artifact on push/PR; `.github/workflows/release.yml` creates a Release and attaches `build/libs/*.jar` when a `v*` tag is pushed. Players should download the JAR from Releases, not from the source tree.
- This project uses the **MIT license**. The repository root's [LICENSE](LICENSE) contains the full text; `LICENSE.txt` retains the template's Minecraft Forge/MCP notices. The license field in `mods.toml` is generated from `mod_license=MIT` in `gradle.properties`.

### License

This project is licensed under the **MIT License** (Copyright © 2026 luo_shan). See [LICENSE](LICENSE) for the full text. `LICENSE.txt` contains the template's Minecraft Forge/MCP notices and is kept as-is.

### Known limitations

- Vanilla recipe books on ordinary container screens do not count volume-inventory items as available ingredients; only the custom E-screen's recipe book is integrated.
- The custom E-screen recipe book's craftability display sees only the currently visible 27 rows; server auto-placement uses the full volume inventory.
- The creative INVENTORY tab has no on-screen capacity/row readout or visible scrollbar (use the mouse wheel). Ordinary container scrollbars respond to click/drag only and do not intercept the mouse wheel.
- Vanilla `/clear` does not clear the volume inventory or installed modules.
- Curios/accessory integration, Mouse Tweaks/JEI compatibility, modded containers and multiplayer compatibility testing are not complete.

---

## Documentation / ドキュメント / 文档

Detailed docs are bilingual English/Chinese. 詳細ドキュメントは英語/中国語のバイリンガルです。详细文档目前为中英双语。

- [Volume rules / 体積ルール / 体积规则](docs/volume-rules.md)
- [Container viewport / コンテナビューポート / 容器视窗](docs/container-viewport.md)
- [UI art specification / UI アート仕様 / 界面美术规格](docs/ui-art-spec.md)
- [Upgrade bag recipes / アップグレードバッグのレシピ / 升级包配方](docs/module-recipes.md)
- [Screenshots / スクリーンショット / 界面截图](docs/screenshots/README.md)
- [Art source / アートソース / 美术源文件](art-source/README.md)
- [Compatibility matrix / 互換性マトリクス / 兼容矩阵](docs/compatibility-matrix.md)
- [Testing / テスト / 测试](docs/testing.md)
- [GitHub release preparation / GitHub リリース準備 / GitHub 发布准备](docs/github-release.md)
- [Git/GitHub beginner tutorial / Git/GitHub 入門 / Git/GitHub 新手教程](docs/git-github-beginner.md)
