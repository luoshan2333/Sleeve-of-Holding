# Git / GitHub 新手教程

For a beginner: how to put this project on GitHub and update it safely.
给第一次使用 Git 的人：如何把这个项目放到 GitHub，并在以后安全地更新。

> 先说结论：不一定要用命令行。**GitHub Desktop（图形界面）最适合新手**。下面先给图形界面
> 路线，再给命令行路线；你只需要选一条。

## 0. Git 和 GitHub 分别是什么？

- **Git**：装在你电脑上的版本管理工具。它把项目保存成一次次“提交（commit）”，可以回退、
  对比、撤销。
- **GitHub**：放 Git 仓库的网站。把电脑上的仓库“推（push）”上去，源代码就在 GitHub 上了。

本项目要传到 GitHub 的仓库根目录是：

```text
C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk
```

**不要**把上一层的 `背包优化` 整个目录当成仓库根目录，因为那里还有本地 Gradle 缓存和其他
测试文件。判断方法：仓库根目录里应该能看到 `build.gradle`、`gradle.properties`、`src` 和
`.github`。

## 1. 安装与首次设置

### 推荐：GitHub Desktop

1. 去 <https://desktop.github.com/> 下载并安装 GitHub Desktop。
2. 打开后点击登录，登录你的 GitHub 账号；没有账号就按提示注册。
3. GitHub Desktop 自带 Git，一般不需要额外安装命令行版 Git。

### 可选：命令行 Git

1. 去 <https://git-scm.com/download/win> 下载 Windows 版 Git，安装时一路用默认选项即可。
2. 打开 PowerShell，检查是否安装成功：

```powershell
git --version
```

3. 首次设置用户名和邮箱（只需做一次）：

```powershell
git config --global user.name "你的名字或GitHub用户名"
git config --global user.email "你的GitHub邮箱"
```

邮箱不需要和登录密码一样；它只是写进提交记录里。

## 2. 把本地项目放进 GitHub（图形界面路线，推荐）

1. 打开 GitHub Desktop，菜单选择 **File → Add Local Repository…**。
2. 选择这个文件夹：
   `C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk`
3. 如果提示“这个目录不是 Git 仓库”，点击 **create a repository**（在这里创建仓库）。
4. 仓库名可以写 `sleeveofholding`，保持本地路径指向上面那个项目目录。
5. 在左下角 “Summary” 输入第一次提交说明，例如：`Initial Sleeve of Holding development snapshot`。
6. 点击 **Commit to main**。
7. 点击顶部或菜单里的 **Publish repository**。
   - 第一次可以先勾选 **Keep this code private**，确认内容无误后再公开；当前项目许可证为 MIT。
   - 确认名称和说明，点击 **Publish repository**。

完成后刷新 GitHub 页面，应该能看到 `src`、`docs`、`.github` 等文件。

### 以后每次修改代码

1. 保存修改。
2. GitHub Desktop 左侧会列出变更文件。
3. 写 Summary（例如 `Add recipe book`）。
4. **Commit to main**。
5. **Push origin**。
6. 如果 GitHub 上有人改了文件，先点 **Fetch origin**，必要时 **Pull origin**，再继续修改。

## 3. 把本地项目放进 GitHub（命令行路线）

适合愿意敲命令，或将来要写标签发布（tag/release）时使用。

### 3.1 创建本地仓库

在 PowerShell 中执行：

```powershell
cd "C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk"
git init -b main
git add .
git status
git commit -m "Initial Sleeve of Holding development snapshot"
```

要点：

- `git init -b main`：创建本地仓库，主分支叫 `main`。
- `git add .`：把当前目录中未被忽略的文件加入暂存区。
- `git status`：**提交前一定要看**，确认没有 `build/`、`run/`、缓存或大文件被加进去。
- `git commit`：生成本地快照。此时还没有上传到 GitHub。

如果旧版 Git 不认识 `-b`，用：

```powershell
git init
git branch -M main
```

### 3.2 在 GitHub 网页创建空仓库

1. 登录 GitHub，点击右上角 **+ → New repository**。
2. 仓库名填 `sleeveofholding`，选择 Public 或 Private。
3. **不要**勾选 “Add a README file”、“Add .gitignore” 或 “Choose a license”，因为本地项目
   已经有这些文件；创建空仓库可以让首次推送最简单。
4. 点击 **Create repository**。

### 3.3 连接并首次推送

在 GitHub 页面会出现一个仓库地址，形如（`<你的用户名>` 换成你的账号名）：

```text
https://github.com/<你的用户名>/sleeveofholding.git
```

在项目目录执行：

```powershell
git remote add origin https://github.com/<你的用户名>/sleeveofholding.git
git push -u origin main
```

首次推送时 Windows 可能弹出浏览器/凭据管理窗口，要求登录 GitHub。按提示登录即可。
以后 `git push` 会记住凭据。

## 4. 以后修改并上传（命令行路线）

```powershell
cd "C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk"
git status
git diff
git add .
git commit -m "简短说明这次改了什么"
git push
```

- `git status`：看哪些文件变了。
- `git diff`：看具体改了哪些行。
- `git add .`：把修改放进暂存区。
- `git commit -m "..."`：生成一次提交。
- `git push`：上传到 GitHub。

如果你在网页上改过文件，推送前可能需要：

```powershell
git pull --rebase origin main
```

有冲突时代码会提示冲突文件，先停下来处理，不要盲目继续。

## 5. 发布版本（可选，但本项目已经准备了自动流程）

项目已经带有两个 GitHub Actions 工作流：

- `.github/workflows/build.yml`：推送代码时自动构建，并把 JAR 作为流水线附件上传。
- `.github/workflows/release.yml`：推送 `v*` 标签时构建，并创建带 JAR 的 GitHub Release。

### 用命令行触发版本发布

先确认 `gradle.properties` 中的 `mod_version` 和标签一致，例如 `0.1.0` 对应 `v0.1.0`：

```powershell
git tag v0.1.0
git push origin v0.1.0
```

然后打开 GitHub 仓库的 **Actions** 页面查看 `Release` 工作流。成功后，仓库的 **Releases**
页面会出现带 JAR 的版本。

### 不用命令行发布

也可以在 GitHub 网页上进入 **Releases → Draft a new release**，填写一个以 `v` 开头的标签
（例如 `v0.1.0`），保存并发布。不要同时手动上传 JAR 和让工作流发布同一个标签，否则可能产生
重复或冲突；**让自动化工作流负责构建并附加 JAR** 即可。

> 当前仓库的自动发布说明见 `docs/github-release.md`。当前许可证为 MIT；公开前建议再检查
> JAR、README 和 `LICENSE`，确认无误后再公开。

## 6. 新手最常遇到的问题

### “Author identity unknown” 或 “Please tell me who you are”

没有设置用户名或邮箱，重新执行：

```powershell
git config --global user.name "你的名字"
git config --global user.email "你的邮箱"
```

### `remote origin already exists`

已经添加过远程地址。查看并修改：

```powershell
git remote -v
git remote set-url origin https://github.com/<你的用户名>/sleeveofholding.git
```

### 推送时报 `rejected` / `non-fast-forward`

通常是 GitHub 网页上创建仓库时初始化了 README 或许可证，导致远程已经有一个提交。两种处理：

- 最简单：删除 GitHub 上的那个空仓库，重新创建一个**完全空**的仓库；
- 或先拉取再推送：

```powershell
git pull --rebase origin main
git push -u origin main
```

### 推送后看不到某个文件

检查 `.gitignore` 是否忽略了它；运行：

```powershell
git status --ignored
```

`build/`、`run/`、本地 Gradle 缓存、日志等本来就不应该上传。

### 认证失败或反复要求登录

安装/更新 Git Credential Manager，使用浏览器登录 GitHub。不要使用 GitHub 登录密码作为
Git 密码；现代 GitHub 使用凭据管理器或令牌。

### 标签发布工作流失败或没触发

确认标签以 `v` 开头、已推送到 GitHub，并查看 **Actions** 页面日志。第一次构建会下载
Minecraft/Forge 依赖，耗时可能较长。如果失败，把 Actions 的错误日志保存下来发给助手。

## 7. 不要提交的东西

项目的 `.gitignore` 已经忽略：

- `build/`、`.gradle/`、`.gradle-user-home/`
- `run/`、`run-data/`、`logs/`
- 本地日志、临时文件、编译后的 JAR

**源代码**和**编译后的 JAR** 是两件事：源代码提交到 Git 仓库；JAR 由 GitHub Actions 构建
并附到 GitHub Release，不直接提交进仓库。

## 8. 第一次上传检查清单

- [ ] 仓库根目录是 `forge-1.20.1-47.4.28-mdk`，不是上一层 `背包优化`。
- [ ] GitHub 上的仓库是空的（或已处理好 README 冲突）。
- [ ] `git status` 中没有 `build/`、`run/`、缓存、JAR。
- [ ] `git config user.name` 和 `user.email` 已设置。
- [ ] 仓库可先设为 Private，准备好公开时再改 Public（当前许可证为 MIT）。
- [ ] 推送后检查 Actions 的 Build 工作流是否成功。
- [ ] 需要发布时，用 `v0.1.0` 这样的标签，让 `release.yml` 构建并附加 JAR。

## 9. 许可证（已选择 MIT）

本项目已经选择 MIT 许可证：

- 仓库根目录的 `LICENSE` 是完整 MIT 条款；
- `gradle.properties` 中为 `mod_license=MIT`，`mods.toml` 会自动读取；
- README 的中/日/英许可证说明已经同步更新。

如果以后想换许可证，直接告诉助手新的许可证名称和版权信息即可，助手会更新 `LICENSE`、
`gradle.properties`、README 和发布文档。

注意：项目根目录现有的 `LICENSE.txt` 是 Minecraft Forge/MDK 自带的声明，不是本模组
`袖里乾坤` 的许可证授权；它应作为模板声明继续保留。

---

## English quick reference

A GitHub Desktop workflow is recommended for beginners:

1. Install GitHub Desktop and sign in.
2. File → Add Local Repository → choose
   `C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk`.
3. Create the repository if prompted, commit, then publish. Keep it private initially if
   desired.
4. For later changes: Summary → Commit to main → Push origin.

Command-line equivalent:

```powershell
cd "C:\Users\luo_shan\Desktop\背包优化\forge-1.20.1-47.4.28-mdk"
git init -b main
git add .
git status
git commit -m "Initial Sleeve of Holding development snapshot"
git remote add origin https://github.com/<owner>/sleeveofholding.git
git push -u origin main
```

Future updates:

```powershell
git status
git add .
git commit -m "Describe the change"
git push
```

Release:

```powershell
git tag v0.1.0
git push origin v0.1.0
```

The `v*` tag triggers `.github/workflows/release.yml`, which builds the JAR and attaches it
to a GitHub Release. Do not commit `build/`, `run/`, local Gradle caches, logs or the
compiled JAR. The repo's `.gitignore` already covers these.

The project uses the MIT license: the repository root contains `LICENSE`, and
`gradle.properties` sets `mod_license=MIT`. If you later change licenses, ask the assistant to
update `LICENSE`, `gradle.properties`, the README and the release documents.
