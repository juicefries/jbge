# Registrable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>` (extends `WithIdentifier`, annotated `@ApiStatus.Experimental`, since 0.0.3)

An interface for registrable objects. `RegistryKey.register(Registrable<T>)` reads `getIdentifier()` as the registration key and `quote()` as the value actually stored in the registry.

| Method | Description |
| --- | --- |
| `Identifier getIdentifier()` | Key used for registration, inherited from `WithIdentifier`. |
| `T quote()` | The value actually stored in the registry; usually `this`, but may be another object. |
| `default Registrable<T> oneself()` | Returns `this` by default; `Registrable2` overrides it to return the concrete self type. |

`getIdentifier()` should return a fixed field, preferably declared `final`, and should stay unchanged for the object's lifetime. Common implementations include `RegistryKey`, `Block`, `BlockGroup`, `BlockStateGroup`, `BlockModel`, `LanguageType`, `LanguageProvider`, `ConfigGroup`, `Publisher` and `Host`.

## Implementation options

- Implement `Registrable<T>` directly: you must provide `quote()` (and override `oneself()` when needed). This suits cases where the registered value is not the object itself or you need full control over the return type.
- Implement [Registrable2](Registrable2.md): intended for classes that are their own registered type. It supplies default `quote()` and `oneself()` implementations returning the concrete type, removing the boilerplate.
- Extend [AbstractRegistrable](AbstractRegistrable.md), [AbstractRegistrable2](AbstractRegistrable2.md) or [AbstractRegistrable3](AbstractRegistrable3.md): three optional abstract base classes covering "no identifier management", "subclass-visible mutable identifier" and "public fixed identifier" respectively. The author does not recommend preferring these abstract classes; implementing the interface directly is usually clearer.

This interface is marked `@ApiStatus.Experimental`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
