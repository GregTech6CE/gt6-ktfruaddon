# gt6-ktfruaddon

这是 [kuzuanpa 的 kTFRUAddon](https://github.com/kuzuanpa/kTFRUAddon) 在 GT6CE 1.0.10（NeoForge 1.21.1）上的适配，模组 id 为 `gt6ktfruaddon`。数据源固定在 [46c0949](https://github.com/kuzuanpa/kTFRUAddon/commit/46c094952164d919a3273816a68329fbcdf95320)。目前提取了 678 行配方和 505 个自有物品，材料、布局和贴图来源见 [NOTICE](NOTICE)。

## 机器与存档

- 原先使用 `BehaviorMachine` 的 172 台机器全部由附属注册和运行，包含 55 台多方块控制器。方块、实体、存储、菜单、能量和结构检查在 `core/machine`，各领域保留自己的算法。5 种压缩气桶也由附属管理，可接受自有压缩机供气。
- 107 台配方机和燃料机仍交给 GT6CE。宿主还负责配方图、材料、结构零件和管道。
- 迁移保留了方块、物品和方块实体的注册名，支持读取旧机器数据。真实旧存档尚未验收，升级前请备份世界。

自有机器可通过公开的 `EnergyBlock` 相互传能，也能接收宿主的主动供能。GT6CE 1.0.10 没有公开向原生电缆或机器主动送能的入口。多方块能量输入接控制器，发电机和蒸汽轮机从结构后部的输出口供能。外壳可按角色转发物品和流体。自有控制器之间会检查零件占用，与宿主控制器之间还不能互斥。超限能量包会被拒绝。

本次适配将三条海水蒸馏配方的输入改为 `Saltwater`。源配方恢复了石墨板和 Naquadria 细线相关的两行，因宿主缺少 `DraconiumAwakened` 和 `Vinegar_Grape` 跳过了另两行。完整提取记录在生成后的 `build/source-recipe-report.txt`。

## 开发

需要 Git、JDK 21 和 Python 3.11+。从源码构建 GT6CE 还需要 JDK 17。

```powershell
.\tools\build-gt6ce.ps1   # 首次构建或宿主固定提交变更后运行
.\gradlew.bat build
.\tools\smoke-boot.ps1    # 在 NeoForge GameTest 服务器验证加载与机器行为
.\gradlew.bat runClient
```

[固定提交](libs/gt6ce/build-commit.txt) 对应 GT6CE `v1.0.10` 的 `4187ac55d`，公共 API 和 NeoForge 附属 SDK 均为 `1.17.0`。`gradle.properties` 声明的宿主版本范围是 `[1.0.10,)`。编译使用公共 API 和 SDK，开发运行使用同一提交的完整宿主。三个 jar 放在 `libs/gt6ce/`，均不提交，也不打进附属成品。

构建脚本只读取相邻的 `..\GregTech6` 或 `..\GregTech6CommunityEdition\GregTech6`，找不到时从 GitHub 克隆。实际构建在忽略目录 `.gt6ce-src` 中进行。可以用 `-DryRun` 核对路径，缺 JDK 17 时可传 `-AutoDownloadJdk`。切换宿主后，用 `-UpdateChecksum` 更新本地运行包校验值。不同环境打出的 jar 可能有字节差异，CI 只警告。

上游检出 `kTFRUAddon/` 只用于生成。输入、脚本和校验方法见 [工具说明](tools/README.md)。本地 `docs/` 和 `GAP.md` 不入库，卡片关闭只表示代码收尾。

## 许可

GNU Affero General Public License 第 3 版。`LICENSE` 是 AGPL-3.0 原文，同样的文本在 `src/main/resources/META-INF/licenses/AGPL-3.0.txt`，随 jar 发布。
