# JavaBlockGameEngine

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/java/JavaBlockGameEngine.md)

`cn.jbge.JavaBlockGameEngine` (implements `ModInitializer`)

Entry point of the built-in core mod `jbge`, where built-in block models, blocks, language types and the base language provider are registered.

## Initialization

`onInitialize()` executes in this order:

1. Loads and registers the base models `jbge:empty` and `jbge:complete` in `Registries.BLOCK_MODEL`.
2. Loads block properties and models for `jbge:air`, `jbge:grass`, `jbge:model_placeholder_block` and `jbge:dirt`, creates `Block` instances and registers them in `Registries.BLOCK`. Air, grass and dirt use `BlockProperties.loadFromFile` (falling back to regular block properties on failure); the placeholder block uses the locked empty properties `BlockProperties.lockoutOf()`.
3. Loads `jbge:language_provider` and registers it in `Registries.LANGUAGE_PROVIDER`.

`MOD_ID` = `"jbge"`.

## BlockIDs

`JavaBlockGameEngine.BlockIDs` stores built-in block identifiers:

| Constant | Identifier | Description |
| --- | --- | --- |
| `AIR` | `jbge:air` | Air block. |
| `GRASS` | `jbge:grass` | Grass block. |
| `DIRT` | `jbge:dirt` | Dirt block. |
| `MODEL_PLACEHOLDER_BLOCK` | `jbge:model_placeholder_block` | Placeholder for complex models; an empty-properties, empty-model shell whose runtime properties are determined by the actual complex block. |

- `BlockIDs.get(Identifier identifier)` reads from `Registries.BLOCK`; a `null` identifier throws `NullPointerException`.
- Registration helpers in `BlockIDs` are private; adding built-in blocks requires changing the engine initialization flow.

Placeholder design: a logical block occupies exactly one cell. Only when a complex model extends outside its owning cell are placeholder blocks used to occupy the surrounding space, allowing unified collision detection. Each placeholder occupies one position and does not carry its own properties. A model contained within one cube does not need a placeholder. Currently only the identifier and empty shell are registered; no placement or rendering logic exists.

## BlockModelIDs

| Constant / method | Description |
| --- | --- |
| `COMPLETE` | `jbge:complete`, the complete cube base model. |
| `EMPTY` | `jbge:empty`, the empty base model. |
| `loadAndRegisterFromFile(Identifier identifier)` | Loads from the block model file and registers in `Registries.BLOCK_MODEL`; `null` throws `NullPointerException`. |
| `get(Identifier identifier)` | Looks up in `Registries.BLOCK_MODEL`; returns `null` when absent; `null` throws `NullPointerException`. |

See [BlockModel](../block/BlockModel.md) for the file format and loading rules.

## LanguageTypes

| Constant | Name |
| --- | --- |
| `ZH_CN` | `zh_cn` → `jbge:zh_cn` |
| `EN_US` | `en_us` → `jbge:en_us` |

Types are registered in `Registries.LANGUAGE_TYPE` and used by language providers.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
