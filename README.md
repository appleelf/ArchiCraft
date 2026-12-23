# ArchiCraft

Minecraft Java 1.20.1 的客户端建筑助手。这个仓库把 ArchiCraft 0.5.18 的 Forge 和 Fabric 源码、基于 [Archivox](https://github.com/ariamather/Archivox) 的建筑工作台、图纸转换器及 MCP 接入脚本放在一起。

在工作台编辑建筑或导入模型，导出 Sponge 图纸后，即可在游戏里预览、移动和施工。有了图纸，预览、材料替换和施工都在本地完成，无需调用 AI。

## 在游戏里使用

先在单人创造模式的超平坦世界试建「云檐小筑」。在游戏完全关闭后，将与加载器匹配的一份 JAR 放入该实例的 mods 目录。Forge 和 Fabric 版本不要混装。多人游戏请遵守服务器规则。

| 操作 | Forge 47.x | Fabric + Fabric API |
| --- | --- | --- |
| 打开图纸库 | F6 | Insert |
| 确认施工或暂停 | F7 | Delete |
| 取消投影 | F9 | End |
| 跟随或锁定位置 | 小键盘 5 | 小键盘 5 |
| 前后、左右移动 | 小键盘 8 / 2、4 / 6 | 小键盘 8 / 2、4 / 6 |

取消投影会保留已放置的方块。生存模式下可检查缺料、选择替换方案、指定补给箱或跳过缺料位置。地形、可达距离和服务器权限会影响施工结果。

## 从源码运行工作台

以下命令在仓库根目录用 PowerShell 7 执行。先安装 Node.js 24 和 pnpm 11.25.0。仓库不包含游戏、Node 运行时、个人配置或构建产物。

~~~powershell
Push-Location Archivox
pnpm install --frozen-lockfile
pnpm build
Pop-Location
.\Run-Studio.cmd
~~~

打开 [本地工作台](http://127.0.0.1:4194/)。将建筑导出为 Sponge v3 的 `.schem` 文件。工作台使用上游界面，导出后需刷新图纸库。

## 生成游戏图纸

在另一个 PowerShell 窗口进入仓库根目录。完成依赖安装后，以下命令会复制示例并生成列表和缩略图，跳过已存在的同名示例。

~~~powershell
$homeDir = if ($env:ARCHICRAFT_HOME) { $env:ARCHICRAFT_HOME } else { Join-Path $HOME 'ArchiCraft' }
$folder = Join-Path $homeDir 'schematics'
New-Item -ItemType Directory -Force -Path $folder | Out-Null
Get-ChildItem ./samples/*.schem | ForEach-Object {
    if (!(Test-Path -LiteralPath (Join-Path $folder $_.Name))) {
        Copy-Item -LiteralPath $_.FullName -Destination $folder
    }
}
node ArchiCraft/bridge.mjs catalog
~~~

有新图纸时，把文件放进同一个 `schematics` 目录，再运行最后一条命令。在游戏里重新打开图纸库。使用自定义路径时，游戏和转换器要读取同一个 `ARCHICRAFT_HOME` 绝对路径。

## 编译客户端

两个版本都使用 JDK 17，建议设置 `JAVA_HOME`。现有脚本依赖本机已准备的开发环境。

- **Forge** 设置 `ARCHICRAFT_MC` 指向含 Forge 47.x、1.20.1 SRG 客户端和依赖的 Minecraft 根目录。进入 `ArchiCraft` 执行 `.\build.ps1`，产物为 `ArchiCraft-0.5.18.jar`。
- **Fabric** 设置 `ARCHICRAFT_FABRIC_CP` 为用分号分隔的完整类路径，包含 1.20.1 intermediary 客户端、Fabric Loader、Fabric API 各模块、Mixin 和游戏依赖。在仓库根目录执行 `.\Fabric\build.ps1`，产物位于 `Fabric/dist`。
- **Forge 测试** 编译完成后，在仓库根目录将 `$env:ARCHICRAFT_HOME` 临时设为 `(Resolve-Path ./ArchiCraft).Path`，按上文生成示例图纸，再进入 `ArchiCraft` 执行 `.\test0518.ps1`。建议使用单独的测试工作副本，部分测试会重建测试文件。

## 目录与来源

- [ArchiCraft](ArchiCraft/) 包含 Forge 客户端、缩略图、图纸桥接、MCP 服务及测试。
- [Fabric](Fabric/) 包含 Fabric 客户端移植及独立构建脚本。
- [release](release/) 保存 Windows 便携包的启动、Codex 配置和测试脚本。[便携版指南](release/ArchiCraft-使用指南.txt) 适用于组装完成的发行包。源码目录不含便携版所需的 runtime 或已构建的网页。
- [Archivox](Archivox/) 保留 ariamather 的 [上游提交 d3df54c](https://github.com/ariamather/Archivox/tree/d3df54cf229ef47166b48de3a71d542ad08c44e6) 源码子集，未包含上游发行包、宣传素材、示例工程及部分测试。Copyright 2026 ariamather。请参阅 [Apache 2.0 许可证](Archivox/LICENSE)、[NOTICE](Archivox/NOTICE.md) 和 [第三方许可](Archivox/licenses/)。
- [samples](samples/) 为 ArchiCraft 的 8 张示例图纸。

Minecraft 属于 Mojang 和 Microsoft。本项目与其无隶属关系。
