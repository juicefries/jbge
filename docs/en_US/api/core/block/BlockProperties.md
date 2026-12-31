# BlockProperties

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/BlockProperties.md)

`cn.jbge.block.BlockProperties` (implements `Lockable`, `Copyable`, `Serializable`)

A mutable collection of block properties stored as "group `Identifier` → property key `String` → [Properties](../api/Properties.md)". Values can be written as `int`, `float`, `boolean`, `String` or `Properties` through `put` overloads. After locking, write operations throw `IllegalStateException`. Reads are lock-free and all writes synchronize on an internal write lock.

## Creation and snapshots

| Method | Description |
| --- | --- |
| `new BlockProperties()` / `BlockProperties.of()` | Creates an empty, unlocked collection. |
| `BlockProperties.lockoutOf()` | Creates an empty, locked collection. |
| `BlockProperties.getRegularBlockProperties()` | Returns locked regular full-block properties: group `jbge:regular_block_properties` with `replaceable=false`, `transparent=false`, `collidable=true`, `complete=true`. |
| `copy()` | Returns an unlocked copy with the same content. |
| `getSheet()` | Returns a copy of the internal `Sheet<Identifier, String, Properties>`. |

## Writing

| Method | Description |
| --- | --- |
| `put(Identifier id, String key, Properties properties)` | Stores a `Properties` value; returns the previous value or `null`. |
| `put(Identifier id, String key, int integer)` / `(..., boolean bool)` / `(..., float floating)` / `(..., String string)` | Typed convenience overloads. |
| `putGroup(Identifier identifier, Map<String, Properties> map)` | Replaces/sets a whole group from a map. |
| `putAll(Sheet<Identifier, String, Properties> sheet)` | Copies all entries from a Sheet. |
| `putAll(BlockProperties blockProperties)` | Copies all entries from another collection. |

`id`, `key`, and the value must not be `null` (`NullPointerException`); writing to a locked collection throws `IllegalStateException`. See source Javadoc for detailed constraints of `putGroup`/`putAll`.

## Queries

| Method | Description |
| --- | --- |
| `get(Identifier identifier, String key)` | Gets a value, or `null` when absent. |
| `contains(Identifier identifier)` | Whether the group exists; `null` returns `false`. |
| `contains(Identifier identifier, String key)` | Whether both group and key exist; `null` arguments return `false`. |
| `keys(Identifier identifier)` | Keys in the group; empty when absent; `null` identifier throws `NullPointerException`. |
| `entrySet(Identifier identifier)` | Snapshot of the group's entries in key order; empty when absent. |
| `getIdentifiers()` | Collection of all group identifiers. |

## Removal and locking

- `remove(Identifier identifier, String key)`: removes a property and returns the old value or `null`.
- `remove(Identifier identifier)`: removes a whole group and returns the removed entries (`entrySet` snapshot).
- `clear()`: clears all groups and properties.
- These write operations throw `IllegalStateException` when locked; `null` identifier/key throws `NullPointerException`.
- `lockout()` locks permanently; `isLockout()` queries; `checkLockout()` throws when locked; `checkNotLocked()` throws when unlocked.

## Text output

| Method | Description |
| --- | --- |
| `toCode()` | Multi-line JSON-style text indented with 4 spaces, e.g. `"jbge:regular_block_properties" : { ... }`, intended for logs and debugging. |
| `toJsonCode()` | Compact single-line JSON without line breaks or indentation, e.g. `{"jbge:regular_block_properties":{"replaceable":true,...}}`. |

Both are generated through `copy()` and public read APIs; strings and keys are JSON-escaped; float values must be finite or `IllegalArgumentException` is thrown. `toString()` returns `BlockProperties{lockout=..., code=...}` using the compact output. `equals`/`hashCode` compare lock state, Sheet and write lock.

## Loading from resources

```java
BlockProperties properties = BlockProperties.loadFromFile(identifier);
BlockProperties strict = BlockProperties.loadFromFile(identifier, defaultConfig);
```

- Resource path: `/data/<namespace>/block/properties/<path>.json`.
- The top-level value must be a JSON object; each group must be a JSON object; each property value must be a boolean, integer, float or string, not an array, object or `null`.
- Numeric text containing `.`, `e` or `E` is parsed as `Float` (must be finite); otherwise as `Integer` (out-of-range values are invalid).
- A successful load returns locked properties.
- Missing, unreadable, malformed or invalid files do not throw; they return the supplied `defaultConfig` (two-arg overload) or regular block properties (one-arg overload). A `null` identifier throws `NullPointerException`; a `null` `defaultConfig` in the two-arg overload also throws `NullPointerException`.

The built-in `air`, `grass`, `dirt` and `model_placeholder_block` property files live in the core resources; absent files fall back to regular block properties.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
