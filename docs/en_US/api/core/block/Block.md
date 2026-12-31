# Block

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/Block.md)

`cn.jbge.block.Block` (implements `Registrable<Block>`, `WithIdentifier`, `Serializable`)

Immutable definition of a block: identifier, default properties and model. A block itself holds no world position or changeable state; those belong to [BlockState](BlockState.md) and world data.

## Fields

| Field | Type | Description |
| --- | --- | --- |
| `identifier` | `Identifier` | Block identifier. |
| `defaultProperties` | `BlockProperties` | Default properties; must already be locked. |
| `model` | `BlockModel` | Block model; cannot be `null`. |

## Constructor

`new Block(Identifier identifier, BlockProperties defaultProperties, BlockModel model)`:

- Any `null` argument throws `NullPointerException`.
- Unlocked `defaultProperties` throws `IllegalStateException`.
- All fields are `public final` after construction.

## Methods

| Method | Description |
| --- | --- |
| `getIdentifier()` | Returns `identifier`. |
| `getDefaultProperties()` | Returns `defaultProperties`. |
| `getModel()` | Returns `model`. |
| `quote()` | Returns `this`. |
| `name()` | Returns the identifier's `path()`. |
| `toString()` | Returns `identifier.toString()`, i.e. `namespace:path`. |

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
