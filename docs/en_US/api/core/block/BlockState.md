# BlockState

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/BlockState.md)

`cn.jbge.block.BlockState` (implements `Serializable`)

A block state: runtime state data for a [Block](Block.md), holding the block, mutable properties and model.

## Fields and constructor

| Field | Type | Description |
| --- | --- | --- |
| `block` | `Block` | Owning block. |
| `model` | `BlockModel` | Model used by this state. |
| `properties` | `BlockProperties` (package-private) | Mutable properties of this state. |

`new BlockState(Block block, BlockProperties properties, BlockModel model)`: any `null` argument throws `NullPointerException`; the supplied properties are neither copied nor locked by the constructor.

## Methods

| Method | Description |
| --- | --- |
| `getBlock()` | Returns the owning block. |
| `getProperties()` | Returns a **copy** of the current properties. |
| `propertiesSettings(Consumer<BlockProperties> consumer)` | Passes the current properties object to `consumer` under an internal lock; a `null` consumer throws `NullPointerException`. If the properties are locked after the consumer returns, they are automatically replaced by an unlocked copy so later modification remains possible. |
| `getModel()` | Returns the model. |
| `getIdentifier()` | Returns the owning block's identifier. |

Multiple states of the same block may each own separate properties; modifying one does not affect another. The default properties loaded from files by [BlockProperties](BlockProperties.md) are locked; runtime states are modified through `propertiesSettings`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
