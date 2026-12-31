# Registrable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>` (extends `WithIdentifier`)

An interface for registrable objects. `RegistryKey.register(Registrable<T>)` reads `getIdentifier()` and `quote()` to perform registration.

| Method | Description |
| --- | --- |
| `Identifier getIdentifier()` | Key used for registration, inherited from `WithIdentifier`. |
| `T quote()` | The value actually stored in the registry; usually `this`, but may be another object. |
| `default Registrable<T> oneself()` | Returns `this` by default. |

`getIdentifier()` should return a fixed field, preferably declared `final`. Implementations include `RegistryKey`, `Block`, `BlockGroup`, `BlockStateGroup`, `BlockModel`, `LanguageType`, `LanguageProvider`, `ConfigGroup`, `Publisher` and `Host`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
