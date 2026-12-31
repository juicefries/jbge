# Block

若需要英文版请见 [English](/docs/en_US/api/core/block/Block.md)

`cn.jbge.block.Block`（实现 `Registrable<Block>`、`WithIdentifier`、`Serializable`）

方块的不可变定义：标识符、默认属性和模型。方块本身不保存世界中的位置与变化状态，这些由 [BlockState](BlockState.md) 和世界数据负责。

## 字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `identifier` | `Identifier` | 方块标识符。 |
| `defaultProperties` | `BlockProperties` | 默认属性，必须已锁定。 |
| `model` | `BlockModel` | 方块模型，不能为 `null`。 |

## 构造

`new Block(Identifier identifier, BlockProperties defaultProperties, BlockModel model)`：

- 任一参数为 `null` 抛 `NullPointerException`。
- `defaultProperties` 未锁定抛 `IllegalStateException`。
- 构造后字段为 `public final`，不再改变。

## 方法

| 方法 | 说明 |
| --- | --- |
| `getIdentifier()` | 返回 `identifier`。 |
| `getDefaultProperties()` | 返回 `defaultProperties`。 |
| `getModel()` | 返回 `model`。 |
| `quote()` | 返回 `this`。 |
| `name()` | 返回标识符的 `path()`。 |
| `toString()` | 返回 `identifier.toString()`，即 `namespace:path`。 |

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
