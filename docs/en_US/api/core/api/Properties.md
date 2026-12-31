# Properties

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Properties.md)

`cn.jbge.api.Properties` (implements `Copyable`, `Serializable`)

A single restricted-type value in a property table. Only `Integer`, `Float`, `Boolean` and `String` are supported, matching [PropertiesType](PropertiesType.md). Instances are immutable; the public field `value` holds the actual object.

## Creation

| Factory | Description |
| --- | --- |
| `Properties.integer(int i)` | Integer value, type `Int`. |
| `Properties.floating(float floating)` | Float value, type `Float`. |
| `Properties.bool(boolean bool)` | Boolean value, type `Bool`. |
| `Properties.string(String string)` | String value, type `String`; `null` throws `NullPointerException`. |
| `Properties.object(Object object)` | Uses the runtime type (`Integer`, `Float`, `Boolean` or `String`); `null` throws `NullPointerException`, other types throw `IllegalArgumentException`. |

## Reading

| Method | Description |
| --- | --- |
| `getValue()` | Returns the stored raw object. |
| `getPropertiesType()` | Returns `Int`, `Float`, `Bool` or `String` based on runtime type. |
| `isInt()` / `isFloat()` / `isBool()` / `isString()` | Runtime type checks. |
| `getAsInt()` | Accepts `Integer` only; otherwise `IllegalArgumentException`. |
| `getAsFloat()` | Accepts `Float`, or widens `Integer` to `float`; otherwise `IllegalArgumentException`. |
| `getAsBool()` | Accepts `Boolean`; also parses strings with `Boolean.parseBoolean` (only case-insensitive `"true"` is true, everything else false); other types throw `IllegalArgumentException`. |
| `getAsString()` | Returns strings directly; converts booleans, integers and floats with `toString()`; other types throw `IllegalArgumentException`. |

```java
Properties p = Properties.floating(0.5f);
float value = p.getAsFloat();
boolean transparent = p.getAsBool();
```

## Other

`copy()` returns a new instance holding the same value (all supported values are immutable); `toString()` returns `Properties[value]`. JSON parsing/formatting is not performed here; [BlockProperties](../block/BlockProperties.md) handles it.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
