# 结构基线

这份文件定义代码形状的判定规则，供开卡和收尾使用。可判定的数字放在 `tools/structure-baseline.json`，两者改动要一起提交。

## 包

- 包职责和依赖方向以 [adding-a-machine.md](adding-a-machine.md) 为准：领域包（processing、gas、kinetic、power、heat、semiconductor、research、network、quantum、fusion）承载机器，`core` 放无领域依赖的公共件，`content`、`generated`、`recipe`、`event`、`client` 各司其职。
- `package` 声明必须与目录一致，检查脚本会比对；包边界由 `PackageDependencyTest` 守卫。
- 包内类数由检查脚本报告，不设阈值，真正的风险在单文件体积。

## 文件

- 一个文件承载一个注册面或一个机器族。新增机器按族落到已有文件；开新族时新建文件，不要塞进不相关的文件。
- 手写文件上限 600 行。到线之后，新增内容先落新文件，下一张卡再拆旧文件。
- 超限文件必须登记在基线里，只许降不许升：记录仓库相对路径和行数。文件缩小时把登记值同步调低；文件不存在了要删掉条目。目前没有登记项。

## 生成物

`src/main/java/com/lombinaxmasson/gt6ktfruaddon/generated/` 下的文件由 `tools/regenerate.py` 生成，不要手改。每个文件带一段 provenance 头（上游版本、GT6CE 版本、生成命令、适配差异）。

- 校验入口是 `python tools/regenerate.py --check`：先比对头部是否最新，再在隔离目录里重跑整条生成链，要求产出与工作区逐字节一致、且重复生成幂等。
- 内容有差异时重跑 `python tools/regenerate.py`；生成器拥有的资源只能改其输入再生成。
- 生成物不受 600 行限制——它们的大小由源数据和生成器决定，结构检查跳过 `generated/`。

## 卡流程

- 开卡：在「文件范围」里写明新增类落在哪个包、哪个文件；跨族的新内容要新建文件。
- 收尾：运行 `python tools/check_structure.py`，并在日志里回答这次有没有该拆的类或该删的临时物；没有就写「无」。
