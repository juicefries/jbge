# Properties

若需要英文版请见 [English](/docs/en_US/api/core/api/Properties.md)

`cn.jbge.api.Properties`（实现 `Copyable`、`Serializable`）

属性表中的单个受限类型值。只支持四种实际类型：`Integer`、`Float`、`Boolean`、`String`，对应 [PropertiesType](PropertiesType.md)。值本身不可变；公开字段 `value` 保存实际值。

## 创建

| 工厂方法 | 说明 |
| --- | --- |
| `Properties.integer(int i)` | 整数，类型 `Int`。 |
| `Properties.floating(float floating)` | 浮点数，类型 `Float`。 |
| `Properties.bool(boolean bool)` | 布尔值，类型 `Bool`。 |
| `Properties.string(String string)` | 字符串，类型 `String`；`null` 抛 `NullPointerException`。 |
| `Properties.object(Object object)` | 按 `Integer` / `Float` / `Boolean` / `String` 实际类型创建；`null` 抛 `NullPointerException`，其他类型抛 `IllegalArgumentException`。 |

## 读取

| 方法 | 说明 |
| --- | --- |
| `getValue()` | 返回存储的原始对象。 |
| `getPropertiesType()` | 根据运行时类型返回 `Int`、`Float`、`Bool` 或 `String`。 |
| `isInt()` / `isFloat()` / `isBool()` / `isString()` | 实际类型判断。 |
| `getAsInt()` | 仅接受整数，否则抛 `IllegalArgumentException`。 |
| `getAsFloat()` | 接受 `Float`，或把 `Integer` 加宽为 `float`；否则抛 `IllegalArgumentException`。 |
| `getAsBool()` | 接受 `Boolean`；也接受字符串并按 `Boolean.parseBoolean` 解析（仅忽略大小写的 `"true"` 为 `true`，其余为 `false`）；其他类型抛 `IllegalArgumentException`。 |
| `getAsString()` | 字符串直接返回；布尔、整数、浮点数用 `toString()` 转换；其他类型抛 `IllegalArgumentException`。 |

```java
Properties p = Properties.floating(0.5f);
float value = p.getAsFloat();
boolean transparent = p.getAsBool();
```

## 其他

`copy()` 返回保存同一值的新实例（支持的值均不可变）；`toString()` 返回 `Properties[value]`。当前不进行 JSON 解析或格式化，这类操作由 [BlockProperties](../block/BlockProperties.md) 完成。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
