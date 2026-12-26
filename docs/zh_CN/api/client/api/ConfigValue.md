# ConfigValue

若需要英文版请见 [English](/docs/en_US/api/client/api/ConfigValue.md)

`cn.jbge.client.api.ConfigGroup.Value`

一个带名称和类型的配置值。字段为公开的 final：

- `String name`：名称。
- `ValueType type`：类型。
- `Object value`：原始值，可以是 `null`、`String`、`Number`、`Boolean` 或 `Block`。

`getValue()`、`getName()`、`getType()` 返回对应内容。类型与原始值必须匹配，否则抛 `IllegalArgumentException`；`Block` 值必须已锁定，否则抛 `IllegalStateException`。

## 工厂方法

| 方法 | 说明 |
| --- | --- |
| `Value.number(String name, Number number)` | 数字；`name` 或 `number` 为 `null` 抛 `NullPointerException`。 |
| `Value.bool(String name, boolean bool)` | 布尔值；`name` 为 `null` 抛 `NullPointerException`。 |
| `Value.string(String name, String string)` | 字符串；`name` 或 `string` 为 `null` 抛 `NullPointerException`。 |
| `Value.block(String name, Block value)` | 嵌套 Block；`value` 必须已锁定；任一参数为 `null` 抛 `NullPointerException`。 |
| `Value.nullptr(String name)` | 空值；`name` 为 `null` 抛 `NullPointerException`。 |
| `Value.type(String name, Object type)` | 根据原始值推断类型并创建对应 Value：`null` 得到空值，`Number`、`Boolean`、`String`、`Block` 分别得到对应类型，其他类型抛 `IllegalArgumentException`。`name` 为 `null` 抛 `NullPointerException`。 |

## ValueType

枚举值：`Number`、`Bool`、`String`、`Block`、`Null`。

`getTypes()` 返回对应的 `Class<?>[]` 副本，各项依次为 `Number.class`、`Boolean.class`、`String.class`、`Block.class`、`null`（`Null` 项对应数组元素为 `null`）。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
