# RegistryKey

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/RegistryKey.md)

`cn.jbge.api.RegistryKey<T>` (implements `Registrable<RegistryKey<T>>`, `Lockable`, `Serializable`)

A table or node in a registry tree. Values are stored under `Identifier` keys, and the table records its own identifier and parent.

## Creation

```java
RegistryKey<String> table = RegistryKey.build(
        Identifier.withNamespace("example-mod", "example_table"), null);
```

`RegistryKey.build(Identifier identifier, RegistryKey<?> parent)`: `parent` may be `null`, `identifier` must not be `null`. The new table is empty and unlocked.

## Registration

| Method | Description |
| --- | --- |
| `register(Identifier key, T value)` | Registers and returns the value. A `null` key or value throws `NullPointerException`; a duplicate key or locked table throws `IllegalStateException`. |
| `register(Registrable<T> val)` | Calls the above with `val.getIdentifier()` and `val.quote()`; a `null` value throws `NullPointerException`. |

Registration uses `ConcurrentHashMap`; an existing key is never overwritten. Entries registered before locking are kept.

## Queries

| Method | Description |
| --- | --- |
| `get(Identifier key)` | Returns the value or `null`; a `null` key throws `NullPointerException`. |
| `get(Registrable<T> registrable)` | Looks up by the object's identifier; `null` throws `NullPointerException`. |
| `getOrDefault(Identifier key, T fallback)` | Returns the registered value or `fallback`; a `null` key throws `NullPointerException`. |
| `getOrDefault(Registrable<T> registrable, T fallback)` | As above by object identifier; `null` throws `NullPointerException`. |
| `contains(Identifier key)` | Whether a value is registered; `null` is treated as absent and returns `false`. |
| `contains(Registrable<T> registrable)` | As above by object identifier; `null` returns `false`. |
| `size()` / `isEmpty()` / `isNonEmpty()` | Number of entries, empty check, non-empty check. |
| `entrySet()` | Read-only live view `Set<Map.Entry<Identifier, T>>`; modifying the view or its entries throws `UnsupportedOperationException`. |
| `getIdentifier()` | This table's identifier. |
| `getParent()` | Parent table; `null` for a root table. |

## Locking

`lockout()` permanently marks the table locked; later `register` calls throw `IllegalStateException`. Locking is idempotent and irreversible. `isLockout()` reports the state. `checkLockout()` throws when locked; `checkNotLocked()` throws when not locked.

## Registrable

`quote()` returns `this`; `oneself()` returns `this` as a `Registrable`. Child tables can therefore be passed directly to `ROOT.register(child)`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
