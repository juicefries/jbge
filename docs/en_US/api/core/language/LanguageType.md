# LanguageType

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/language/LanguageType.md)

`cn.jbge.language.LanguageType` (implements `Registrable<LanguageType>`, `Serializable`)

A language type declared by its name. The name derives an identifier under the default namespace `jbge`, e.g. `zh_cn` → `jbge:zh_cn` and `en_us` → `jbge:en_us`. Instances are immutable.

## Field and constructor

- `public final String name`: language name.
- `new LanguageType(String name)`: `null` throws `NullPointerException`, blank throws `IllegalArgumentException`.

## Methods

| Method | Description |
| --- | --- |
| `getIdentifier()` | Returns `Identifier.withDefaultNamespace(name)`. |
| `getName()` | Returns the name. |
| `quote()` | Returns `this`. |
| `toString()` | Returns the name. |
| `equals(Object)` / `hashCode()` | Compare/hash by name. |

Deserialization validates the name again through a custom `readObject`; invalid names are rejected. Built-in language types are registered in `JavaBlockGameEngine.LanguageTypes` and stored in `Registries.LANGUAGE_TYPE`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
