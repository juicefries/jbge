# Registrable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>` (`@ApiStatus.Experimental`)

Interface for registrable objects. `RegistryKey.register(Registrable<T>)` reads these methods to perform registration.

| Method | Description |
| --- | --- |
| `Identifier getIdentifier()` | The key used for registration. |
| `T quote()` | The value actually registered in the table. |
| `oneself()` | Returns `this` by default. |

[Host](../../client/api/Host.md) and [Publisher](../../client/event/Publisher.md) implement this interface.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
