# ConfigValue

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/ConfigValue.md)

`cn.jbge.client.api.ConfigGroup.Value`

A configuration value with a name and a type. Fields are public and final:

- `String name`: the name.
- `ValueType type`: the type.
- `Object value`: the raw value, which may be `null`, `String`, `Number`, `Boolean` or `Block`.

`getValue()`, `getName()` and `getType()` return the corresponding content. The type and raw value must match, otherwise `IllegalArgumentException` is thrown. A `Block` value must be locked, otherwise `IllegalStateException` is thrown.

## Factory methods

| Method | Description |
| --- | --- |
| `Value.number(String name, Number number)` | Number; a `null` `name` or `number` throws `NullPointerException`. |
| `Value.bool(String name, boolean bool)` | Boolean; a `null` `name` throws `NullPointerException`. |
| `Value.string(String name, String string)` | String; a `null` `name` or `string` throws `NullPointerException`. |
| `Value.block(String name, Block value)` | Nested Block; `value` must be locked; a `null` argument throws `NullPointerException`. |
| `Value.nullptr(String name)` | Null value; a `null` `name` throws `NullPointerException`. |
| `Value.type(String name, Object type)` | Infers the type from the raw value and creates the matching Value: `null` produces a null value; `Number`, `Boolean`, `String` and `Block` produce the corresponding type; other types throw `IllegalArgumentException`. A `null` `name` throws `NullPointerException`. |

## ValueType

Enum values: `Number`, `Bool`, `String`, `Block`, `Null`.

`getTypes()` returns a copy of the corresponding `Class<?>[]`: `Number.class`, `Boolean.class`, `String.class`, `Block.class`, and `null` (the array element for the `Null` item is `null`).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
