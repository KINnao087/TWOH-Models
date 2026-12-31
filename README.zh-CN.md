# TWOH Models

[English](README.md) · **简体中文**

**「现实覆写」中文指令模型 · Minecraft Java 1.16.5**

把玩家的中文请求解析为可校验的操作计划。简单请求在本地 CPU 上处理，复杂或不明确的请求留给上层 Agent。这里是独立推理模型和离线解码器，不是 Mod 本体。

**[下载玩家权重包 · 15.87 MiB](https://github.com/KINnao087/TWOH-Models/raw/refs/heads/main/models/TWOH-models-beta1.0.zip)** · [模型架构与训练说明](docs/README.zh-CN.md) · [SHA-256](models/SHA256SUMS) · [TWOH Mod](https://github.com/KINnao087/Rotp-TheWorldOverHaven)

## 请求示例

当前模型针对中文输入训练。英文版中的译文仅用于解释示例。

| 玩家输入 | 本地模型的处理 |
|---|---|
| 给我整100只羊呗 | 生成 100 次召唤羊的计划 |
| 给一套钻石甲 | 生成头盔、胸甲、护腿和靴子四条发放指令 |
| 周围半径100格区域召唤100个闪电 | 生成半径 100 格、共 100 次的落雷计划 |
| 别召唤100只羊 | 不在本地执行 |
| 帮我建造一个村庄 | 转交上层规划，不尝试在本地拼出部分指令 |

## 游戏安装

1. 安装支持 `TWGB` 语义模型的 TWOH Mod。关闭游戏或服务器，备份旧权重。
2. 下载上面的 ZIP，把**里面的三个文件**解压到当前游戏实例的 `config/twoh-agent/models/`。独立服务器放在服务端。
3. 重启游戏或服务器。在拥有相应权限时，打开 Agent 输入请求，或试试 `/twoh agent 给我一套钻石甲`。

```text
config/twoh-agent/models/
├── rewrite-v1.bin
├── semantic-v2.bin
└── expansion-v1.bin
```

不要把模型 ZIP 放入 `mods/`，也不要在 `models/` 下再套一层目录。游戏推理不需要 Python、CUDA 或在线模型服务。复杂任务的处理依赖 Mod 的上层配置。语音识别不包含在这三份指令模型里。

## 不启动 Minecraft，直接试句

准备 Python 3.10+ 和 JDK 8（确保 `java`、`javac` 在 PATH 中）。从仓库根目录运行，Python 仅用于校验、解压和编译，不需要第三方包。

```sh
python run.py test
python run.py try
```

第一条检查 ZIP 和三个文件的 SHA-256，编译 Java 源码，再对比 [6 条回归用例](decoder/cases.tsv) 的完整计划。第二条进入交互模式，每行一句，空行退出。要检查自己的权重，可用 `python run.py test --models path/to/models`。仅校验解压用 `python run.py extract`，结果在 `work/models/`，不会覆盖同名但不同内容的文件。

离线工具**不会执行命令**，不加载存档、在线玩家或其他模组的动态注册表，也不会调用 API。测试通过不等于已在某个世界成功执行。

## 仓库内容

- [models/](models/)：配套玩家权重包与校验值，配方 `word379`，语义格式 `TWGB`。
- [decoder/](decoder/)：不依赖 Forge 的 Java 推理、计划校验和命令行试句工具。
- [docs/](docs/README.zh-CN.md)：模型分工、训练准备、数据标注和验证流程。

本仓库不含训练语料、教师与浮点检查点、游戏存档或 Mod 本体。仅靠推理权重无法复现完整训练。

## 许可

项目代码沿用仓库的 [GNU GPL v3.0](LICENSE)。语义模型包含基于 BAAI/bge-small-zh-v1.5 调整和量化的层，请保留 [BGE 来源与 MIT 许可声明](NOTICE-BGE.txt)。
