# TWOH Reality Overwrite · Architecture and training

**English** · [简体中文](README.zh-CN.md)

[Installation and offline testing](../README.md) · [Java decoder](../decoder/src/com/inza/twoh/command/agent/local/) · [Checksums](../models/SHA256SUMS)

Minecraft: Java Edition 1.16.5 · Training recipe `word379` · Semantic format `TWGB`

**You can run inference from this repository.** Reproducing training requires separate tools, corpora, a teacher model, and checkpoints. Cloning this repository does not supply those materials. The player weights are not training checkpoints.

## From a request to a command plan

```text
Agent text or a speech transcript
  → Identify registry entries, numbers, players, and units; keep their positions
  → Propose and review candidate actions with general and specialized models
  → Bind the original values in Java; check intent, scope, and required arguments
  ├─ Supported and complete → LocalPlan → server permission and world checks → execution
  ├─ Known limit            → NOTICE → explain the limit without executing
  └─ Complex or uncertain   → forward the original request to the configured Agent
```

This describes responsibilities, not a fixed sequence of networks for every request. The mod registers the command through `MiniAgentCommand.register`. The decoder enters through `LocalInterpreter.plan`. Java uses `ModelFiles` to select the directory and `IntentModel`, `SemanticModel`, and `ExpansionModel` to read the weights. The server has the final say on permissions, registry entries, and numerical limits. A deferred request cannot be fulfilled by an unconfigured service.

| File | Architecture and purpose | Treatment in the original recipe |
|---|---|---|
| `rewrite-v1.bin` | Character n-grams and linear classifiers identify basic actions, argument roles, and clause boundaries. | Reuse the compatible file. |
| `expansion-v1.bin` | Hashed character 1–3-grams → 1,536 features → 16 ReLU units → abstain, give armor, or summon. | Reuse the compatible file. |
| `semantic-v2.bin` | A legacy semantic prefix, bidirectional GRUs, candidate review, context selection, and full-sentence Transformers. | Retrain the added networks and export as TWGB. |

### How the semantic branches work together

| Branch | Task | Example error it targets |
|---|---|---|
| `typed` | A bidirectional GRU reads typed tokens and predicts the action, whether to act, and four argument positions. | Confusing the target, quantity, recipient, and secondary argument. |
| `literal` | A second bidirectional GRU retains more of the original wording and independently assesses intent. | Summoning an entity just because the player mentioned it. |
| `critic` | Compare a candidate with alternatives that change the action or swap arguments. | Picking the right action but giving the quantity to the wrong player. |
| `outer` | Hide the inner command and inspect the surrounding text for a request to act now. | Acting on a quotation, a negation, or a hypothetical. |
| `mode` | Mask item and entity categories to distinguish giving, spawning, location, and time from context. | Treating every occurrence of “给我” (“for me”) as an item request. |
| `scope` | Check qualifications, constraints, and the relationship between quantities. | Reading “I have 17, bring me up to 40” as “give me 40 more.” |

Three context networks build on the core networks. Three small selectors review 104 numerical features per candidate without seeing raw item names. Two Transformers use relative and absolute positions to review the whole sentence. Other heads check whether to act, how to interpret the original wording, and which targets the request covers. None of these networks generates arbitrary command strings.

The absolute-position branch uses soft targets and a four-layer teacher derived from `BAAI/bge-small-zh-v1.5`. The recipe starts with the materials in the separate training kit. It does not pretrain BGE from scratch, and the game does not load the teacher. Retain the [BGE notice](../NOTICE-BGE.txt) from `data/review/NOTICE-BGE.txt` when redistributing derived weights.

## Prerequisites

| Goal | Requirements |
|---|---|
| Check the bundled model | Python 3.10+, JDK 8, and `python run.py test` |
| Quantize and export again | Training kit, floating-point checkpoints, compatible models, Python, NumPy, and PyTorch. CPU is sufficient. |
| Train the semantic networks | Also an NVIDIA CUDA environment, annotated views, initialization checkpoints, soft targets, and calibration features. |
| Rebuild the dataset | Original requests, labeled argument positions, reference commands, and the Minecraft 1.16.5 registries and command parser. |

The original recipe used PyTorch 2.5.1 and CUDA 12.1. CPU repacking was verified with Python 3.10.20, NumPy 2.0.1, and PyTorch 2.5.1. Training memory depends on the network and batch size, not the compressed download size.

## Annotation and checkpoint selection

In the training kit, `data/typed/train.tsv` and `data/literal/train.tsv` are headerless UTF-8 files. Each row has seven tab-separated fields: **normalized input, action, item or entity position, primary quantity position, recipient position, secondary argument position, and sample weight**. Positions start at 1. A zero marks a missing value; −1 disables supervision for that position. Different views can supervise different pointers.

For example, in “给我一个二级速度，时长十五秒” (“Give me Speed II for 15 seconds”), the effect is Speed, the duration is 15 seconds, and the secondary argument is level II. The model predicts their positions in the normalized sequence. Java retrieves the original values. Reordering the two numbers must not swap their roles.

The `heads` section of `recipe.json` records the following results. **These are the original selections, not fixed stopping points for future runs.**

| Core branch | Training records | Epochs trained | Selected epoch |
|---|---:|---:|---:|
| typed | 3,255,467 | 42 | 39 |
| literal | 3,999,579 | 42 | 35 |
| critic | 5,533,245 | 36 | 33 |
| outer | 529,550 | 27 | 15 |
| mode | 947,938 | 35 | 31 |
| scope | 313,001 | 32 | 30 |

One request can produce several views and counterexamples. Adding these counts would overstate the number of distinct requests. Training fits the core networks first, initializes the context networks from them, then trains the selectors and full-sentence reviewers before quantization and export. Inspect each branch’s `metrics.json` and the final receipt. The development split selects checkpoints; it is not a blind test.

## Running the original recipe

If you already have the separate `TWOH-training-word379.zip`, verify its source and SHA-256 before loading any checkpoints:

`3cad3057cbae8abe6b0ae31df3847c7c7a5ec5ac44a1c7ea0a07a2a51b846368`

Extract the kit and run the commands below from **the TWOH-training directory containing `agentkit.py`**, not this repository’s root. Do not use `python -O`: the checks rely on assertions.

| Command | Purpose |
|---|---|
| `python -B -X utf8 agentkit.py verify` | Check fingerprints, split overlap, label statistics, and provenance. |
| `python -B -X utf8 agentkit.py repack` | Export the three inference files from release checkpoints and check for `exact=true` in the receipt. |
| `python -B -X utf8 agentkit.py smoke` | Run two epochs on a small GPU sample. Do not deploy the result. |
| `python -B -X utf8 agentkit.py train` | Retrain the core, context, and full-sentence review modules on the GPU. |

Every action except `verify` creates a separate `runs/<action>-<time>-<pid>/` directory. Take **`models/`** and `receipt.json` from that run, not the intermediate `base/` directory. After retraining, `exact` may be `null`; evaluate the new model on independent data. Use `repack` if you need byte-for-byte reproduction of the release.

## Custom data and new languages

Changing the data or language requires a new recipe, not just another run of `train`.

1. **Label the full request and expected outcome.** Include paraphrases, units, player names, ambiguous names, negation, corrections, quotations, and complex tasks. Distinguish “bring the total to 40” from “give me 40 more.” Include requests that must not run.
2. **Split before augmentation.** Group examples by author, prompt family, and sentence pattern after masking numbers and entities. Keep groups together. Reserve a test set that never influences checkpoint selection, thresholds, or data corrections. Validate local targets against the 1.16.5 registries and command parser, then check their meaning manually.
3. **Rebuild derived inputs.** Match Java normalization and slot boundaries. Regenerate affected `typed`, `literal`, counterfactual, context, and full-sentence views and soft targets. If upstream models or Java decoding change, extract the 104 features in `data/selector` again and recalibrate independently. Old caches cannot validate a new model.
4. **Create new manifests.** Update split-specific `manifest.json` files, distributions, initialization dependencies, and input hashes. Keep independent checks. Compute release hashes from the accepted output instead of copying `recipe.json → final` from the original.
5. **Keep the runtime compatible.** New languages may need changes to tokenization, numbers, classifiers, aliases, and intent cues. New actions need corresponding Java plans, decoders, and permission checks. Version the exporter and reader together when changing model structure or label IDs.

## Evaluation and compatibility

Place the three candidate files in a separate directory. From this repository’s root, run `python run.py test --models path/to/models`. Inspect the request, expected plan, and predicted plan in `work/predictions.tsv`. In the test format, `@api` means local abstention, while `@repeat` and `@storm` describe batches. They are not Minecraft chat commands.

Compare the old model and candidate on the same unseen requests. Count exact matches, deferrals, explicit limits, wrong actions, and target or quantity errors separately. Investigate new unintended actions and regressions. Then test permissions, registry entries, spawn locations, limits, and cancellation in isolated single-player and multi-mod worlds. Measure cold start, warm inference, and world execution separately.

The filename is still `semantic-v2.bin`. Its `TWGB` header contains the uncompressed length and CRC32, followed by zlib data. The Java reader limits the **uncompressed** payload to 17 MiB. Renaming a file does not make an older reader compatible. Raw PyTorch, ONNX, and GGUF files are not drop-in replacements.

### word379 release checksums

| File | Bytes | SHA-256 |
|---|---:|---|
| `rewrite-v1.bin` | 359,031 | `0b11ebf5e8c14ac4b7ff7cf19287920bdb7e83917d63525146817cf52ec2c533` |
| `semantic-v2.bin` | 16,256,382 | `25619880d54cb8daf10fdff9c25e6e7ade1f6247c02803399ba58812ee9479d1` |
| `expansion-v1.bin` | 30,964 | `28f74480d6f108faf64cac7f23a4e56c7d8f0da8a14ddc451db58139fbfbb39f` |
