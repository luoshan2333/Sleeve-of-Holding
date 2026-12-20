# GitHub release preparation / GitHub 发布准备

## Current state / 当前状态

- The project is a local workspace; no `.git` repository or GitHub remote has been created yet.
- A fresh local JAR can be produced under `build/libs/`.
- Build and release workflow files are prepared under `.github/workflows/`.
- The mod license is **MIT**; the full text is in `LICENSE` at the repository root. Keep the
  template's `LICENSE.txt` (Minecraft Forge/MCP notices) as well.
- A beginner-friendly walkthrough (GitHub Desktop and command line) is available at
  [git-github-beginner.md](git-github-beginner.md).

- 项目目前只是本地工作区；尚未创建 `.git` 仓库或 GitHub 远程。
- 可在 `build/libs/` 下生成最新本地 JAR。
- `.github/workflows/` 下已经准备好构建和发布工作流。
- 模组许可证已选择为 **MIT**；完整条款在仓库根目录的 `LICENSE`。模板自带的 `LICENSE.txt`
  （Minecraft Forge/MCP 声明）也一并保留。
- 面向新手的 Git/GitHub 图文步骤（GitHub Desktop 与命令行两种方式）见
  [git-github-beginner.md](git-github-beginner.md)。

## Before publishing / 发布前

1. The license is already set to **MIT**: `LICENSE` is in the repository root and
   `gradle.properties` contains `mod_license=MIT`. Keep `LICENSE.txt` for the template's
   Minecraft Forge/MCP notices.
2. Confirm the version in `gradle.properties` and the release tag match, for example `0.1.0`
   and `v0.1.0`.
3. Decide whether the GitHub repository will be public or private.

1. 许可证已经设为 **MIT**：仓库根目录有 `LICENSE`，`gradle.properties` 中为
   `mod_license=MIT`。模板自带的 `LICENSE.txt`（Minecraft Forge/MCP 声明）继续保留。
2. 确认 `gradle.properties` 中的版本与发布标签一致，例如 `0.1.0` 对应 `v0.1.0`。
3. 决定 GitHub 仓库是公开还是私有。

## Initial upload / 首次上传

From the project root, after `git` is installed and authenticated:

在安装并完成认证的 `git` 环境中，在项目根目录执行：

```bash
git init -b main
git add .
git status
git commit -m "Initial Sleeve of Holding development snapshot"
git remote add origin git@github.com:<owner>/<repo>.git
git push -u origin main
```

The `.gitignore` excludes `build/`, `run/`, local Gradle caches and logs. Do not commit the
compiled JAR; it is produced by CI and attached to GitHub Releases.

`.gitignore` 会排除 `build/`、`run/`、本地 Gradle 缓存和日志。不要提交编译后的 JAR；它应由
CI 生成并附加到 GitHub Releases。

## Automated build / 自动构建

`.github/workflows/build.yml` runs on pushes, pull requests and manual dispatches. It:

- checks out the repository;
- sets up JDK 17 and Gradle;
- runs `./gradlew build`;
- uploads `build/libs/*.jar` as a workflow artifact.

`.github/workflows/build.yml` 会在推送、拉取请求和手动触发时运行。它会：

- 检出仓库；
- 设置 JDK 17 和 Gradle；
- 运行 `./gradlew build`；
- 将 `build/libs/*.jar` 作为工作流附件上传。

## Release / 发布

After the version and license are ready:

版本和许可证准备好后：

```bash
git tag v0.1.0
git push origin v0.1.0
```

Pushing a `v*` tag triggers `.github/workflows/release.yml`. That workflow builds the JAR and
creates a GitHub Release with the JAR attached. Release notes are generated from the tag and
commit history; review them before announcing the release.

推送 `v*` 标签会触发 `.github/workflows/release.yml`。该工作流会构建 JAR，并创建附带 JAR 的
GitHub Release。发布说明会从标签和提交历史生成；对外公布前请先审核。

## Credentials / 凭据

No GitHub account, token or remote URL is stored in this workspace. Publishing requires the
project owner's own authorized Git credentials or an approved automation token. Do not store
tokens or passwords in the repository.

本工作区没有保存任何 GitHub 账号、令牌或远程地址。发布需要项目所有者自己的已授权 Git 凭据，
或经批准的自动化令牌。不要把令牌或密码写进仓库。

## Release notes reminder / 发布说明提醒

A 0.1.0 release should explicitly state the known limitations:

- vanilla recipe books on ordinary container screens (including the 3×3 crafting table) do not
  count volume-inventory items as available ingredients; only the custom E-screen's recipe book
  is integrated;
- the custom E-screen's recipe-book craftability display only sees the visible 27 volume rows,
  while server auto-placement uses the full volume inventory;
- ordinary container viewports have a scrollbar, but it responds to click/drag only; the mouse
  wheel is not intercepted there;
- the creative INVENTORY tab has no on-screen capacity/row indicator or scrollbar (the mouse
  wheel scrolls the rows), and vanilla `/clear` does not clear the volume inventory or installed
  modules;
- Curios/accessory integration is not included;
- mod compatibility testing (Mouse Tweaks, JEI, modded containers, multiplayer) is not complete.

0.1.0 发布说明应明确列出已知限制：

- 普通容器界面（包括 3×3 工作台）上的原版配方书不会把体积背包物品算作可用材料；只有自定义
  E 键界面配方书已接入；
- 自定义 E 键界面配方书的可合成性显示只看可见的 27 行，服务端自动放置使用完整体积背包；
- 普通容器视窗有滚动条，但只响应点击/拖动，不拦截鼠标滚轮；
- 创造模式 INVENTORY 标签没有屏幕内容量/行数读数，也没有滚动条（鼠标滚轮滚动行）；原版
  `/clear` 不会清空体积背包或已安装模块；
- 不包含 Curios/饰品栏接入；
- 模组兼容测试（Mouse Tweaks、JEI、模组容器、多人）尚未完成。
