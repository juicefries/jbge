# BlockState

若需要英文版请见 [English](/docs/en_US/api/core/block/BlockState.md)

`cn.jbge.block.BlockState`（实现 `Serializable`）

方块状态：某个 [Block](Block.md) 在运行时的一份状态数据，包含方块、可变属性和模型。

## 字段与构造

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `block` | `Block` | 所属方块。 |
| `model` | `BlockModel` | 当前状态使用的模型。 |
| `properties` | `BlockProperties`（包内可见） | 当前状态的属性，可变。 |

`new BlockState(Block block, BlockProperties properties, BlockModel model)`：任一参数为 `null` 抛 `NullPointerException`；传入的属性集合不会在构造时复制，也不会被锁定。

## 方法

| 方法 | 说明 |
| --- | --- |
| `getBlock()` | 返回所属方块。 |
| `getProperties()` | 返回当前属性的**副本**。 |
| `propertiesSettings(Consumer<BlockProperties> consumer)` | 在内部锁中把当前属性对象交给 `consumer` 修改；`consumer` 为 `null` 抛 `NullPointerException`。若修改后属性被锁定，会自动替换为一份未锁定的副本，保证之后仍可继续修改。 |
| `getModel()` | 返回模型。 |
| `getIdentifier()` | 返回所属方块的标识符。 |

同一方块的多个状态可以各自拥有独立属性；修改一个状态不会影响其他状态。文件加载的默认属性由 [BlockProperties](BlockProperties.md) 产生（已锁定），运行时状态通过 `propertiesSettings` 修改。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
