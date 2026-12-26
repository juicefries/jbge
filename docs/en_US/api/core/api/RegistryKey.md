# RegistryKey

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/RegistryKey.md)

`cn.jbge.api.RegistryKey<T>`

A table or node in a registry tree. A table stores values keyed by `Identifier`, and records its own identifier and parent table.

## Creation

```java
RegistryKey<String> table = RegistryKey.build(
        Identifier.withNamespace("example-mod", "example_table"), null);
```

`RegistryKey.build(Identifier identifier, RegistryKey<?> parent)`: `parent` may be `null`; `identifier` must not be `null`.

## Registration

| Method | Description |
| --- | --- |
| `register(Identifier key, T value)` | Registers a value and returns it. A `null` key or value throws `NullPointerException`; an existing key or a frozen table throws `IllegalStateException`. |
| `register(Registrable<T> val)` | Calls the method above with `val.getIdentifier()` and `val.quote()`. A `null` `val` throws `NullPointerException`. |

## Queries

| Method | Description |
| --- | --- |
| `get(Identifier key)` | Returns `null` when absent. |
| `getOrDefault(Identifier key, T fallback)` | Returns `fallback` when absent. |
| `contains(Identifier key)` | Whether the key exists. |
| `size()` | Number of entries. |
| `entrySet()` | Read-only `Set<Map.Entry<Identifier, T>>` view. |
| `getIdentifier()` | The table identifier. |
| `getParent()` | The parent table; `null` for the root. |

## Freezing

`freeze()` marks the table as frozen; subsequent `register` calls throw `IllegalStateException`. `isFrozen()` returns the frozen state. Both are marked `@Deprecated`; calling them is not required.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
