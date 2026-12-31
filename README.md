# TWOH Models

**English** · [简体中文](README.zh-CN.md)

**Reality Overwrite for Minecraft: Java Edition 1.16.5**

TWOH turns Chinese player requests into command plans that the server can check before execution. The local model handles simple requests on the CPU and leaves complex or ambiguous ones to the mod’s Agent. This repository contains the inference weights and a standalone Java decoder, not the mod itself.

**[Download the model pack · 15.87 MiB](https://github.com/KINnao087/TWOH-Models/raw/refs/heads/main/models/TWOH-models-beta1.0.zip)** · [Architecture and training](docs/README.md) · [SHA-256 checksums](models/SHA256SUMS) · [TWOH mod](https://github.com/KINnao087/Rotp-TheWorldOverHaven)

## What can I ask?

**Use the Chinese text in the first column.** The English translations explain the examples; this release is trained for Chinese input.

| Try this in the Agent | English meaning | Local decision |
|---|---|---|
| 给我整100只羊呗 | Spawn 100 sheep for me. | Plan 100 sheep summons. |
| 给一套钻石甲 | Give me a full set of diamond armor. | Give a helmet, chestplate, leggings, and boots. |
| 周围半径100格区域召唤100个闪电 | Summon 100 lightning bolts within 100 blocks of me. | Plan 100 strikes with a radius of 100 blocks. |
| 别召唤100只羊 | Don’t spawn 100 sheep. | Do not execute locally. |
| 帮我建造一个村庄 | Build me a village. | Defer the whole request rather than execute a partial plan. |

## Install the weights

1. Install a version of the [TWOH mod](https://github.com/KINnao087/Rotp-TheWorldOverHaven) that supports the `TWGB` semantic model. Stop the game or server and back up any existing weights.
2. Extract the **three files inside the ZIP** directly into `config/twoh-agent/models/` in your active game instance. For multiplayer on a dedicated server, install them on the server.
3. Restart the game or server. With the required permissions, enter a request in the Agent or try `/twoh agent 给我一套钻石甲`.

```text
config/twoh-agent/models/
├── rewrite-v1.bin
├── semantic-v2.bin
└── expansion-v1.bin
```

Do not put the ZIP in `mods/` or add another folder under `models/`. In-game inference needs no Python, CUDA, or online model service. Complex requests depend on how the mod’s Agent is configured. The pack does not include speech recognition.

## Try the decoder without Minecraft

Install Python 3.10+ and JDK 8. Make sure `java` and `javac` are on your PATH. Run these commands from the repository root. The launcher uses only the Python standard library.

```sh
python run.py test
python run.py try
```

- **Test** verifies the ZIP and all three weights against their SHA-256 checksums, compiles the Java sources, and compares complete plans for [six regression cases](decoder/cases.tsv).
- **Try** starts an interactive session. Enter one Chinese request per line. Submit an empty line to quit. The console reports its decisions in Chinese.

To test your own weights, run `python run.py test --models path/to/models`. To verify and extract the bundled weights without compiling Java, run `python run.py extract`. It writes to `work/models/` and refuses to overwrite files with different contents.

The offline tool **never executes commands**. It does not load saves, online players, or other mods’ dynamic registries, and it makes no API calls. A matching plan does not guarantee that a particular world will allow the action.

## Repository contents

- [models/](models/): player ZIP and checksums for the `word379` recipe and `TWGB` format.
- [decoder/](decoder/): standalone Java inference, plan checks, and interactive console. No Forge dependency.
- [docs/](docs/README.md): architecture, training prerequisites, annotation, and evaluation.

Training corpora, the teacher model, floating-point checkpoints, game saves, and the mod itself are not included. The inference weights alone cannot reproduce training.

## License

The code is licensed under [GNU GPL v3.0](LICENSE). The semantic model includes layers adapted and quantized from BAAI/bge-small-zh-v1.5. Retain the [BGE attribution and MIT license](NOTICE-BGE.txt) when redistributing them.
