# ConfigBlock

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/ConfigBlock.md)

`cn.jbge.client.api.ConfigGroup.Block` (implements `Lockable`, `Copyable`)

A named collection of configuration values. The name is stored in the public field `name`. Values are stored under their names.

## Creation

| Method | Description |
| --- | --- |
| `new Block(String name)` | A `null` `name` throws `NullPointerException`. |
| `new Block()` | Deprecated; the name is `UntitledBlock`. |
| `Block.build(String name)` | Deprecated; equivalent to the constructor. |
| `Block.build()` | Deprecated; equivalent to `new Block()`. |
| `Block.buildExpectedTemplateBlock()` | An empty Block named `ExpectedTemplate`. |
| `Block.buildReadCacheBlock()` | An empty Block named `ReadCache`. |
| `Block.buildModifyCacheBlock()` | An empty Block named `ModifyCache`. |

`getName()` returns `name`.

## Locking

- `lockout()`: marks the Block as locked; all subsequent write operations throw `IllegalStateException`. Locking cannot be undone.
- `isLockout()`: whether the Block is locked.
- `checkLockout()`: throws `IllegalStateException` when locked.
- `checkNotLocked()`: throws `IllegalStateException` when **not** locked. The name points the opposite way from `checkLockout()`; follow the actual behavior.
- `copy()`: returns a copy as a **new, unlocked** Block with the same name; copies of nested Blocks are locked.

A Block must be locked before it is added to another Block as a `Value.block`.

## Writing

Every write operation checks that the Block is not locked first, and returns the previous value under the same name:

| Method | Description |
| --- | --- |
| `put(Value value)` | Writes a Value. A `null` `value` throws `NullPointerException`. |
| `put(String key, Number number)` | Writes a number. A `null` `key` or `number` throws `NullPointerException`. |
| `put(String key, boolean bool)` | Writes a boolean. A `null` `key` throws `NullPointerException`. |
| `put(String key, String string)` | Writes a string. A `null` `key` or `string` throws `NullPointerException`. |
| `put(Block block)` | Writes a nested Block under `block.name`; `block` must be locked. |
| `put(String key, Block block)` | Deprecated; writes a nested Block under the given key; `block` must be locked. |
| `put(String key)` | Writes a null value (`Value.nullptr(key)`); marked `NotRecommended`. |
| `putAll(Block block)` | Writes every value in `block` one by one; `block` and its nested Blocks are copied, and nested copies are locked. A `null` `block` throws `NullPointerException`. |
| `clear()` | Removes every value. |

When there is no previous value, the return value is a null value with that key (matching `Value.nullptr(key)`), not Java `null`.

## Reading

| Method | Description |
| --- | --- |
| `get(String key)` | Returns the value; when the key is absent, returns `Value.nullptr(key)`; a `null` `key` throws `NullPointerException`. |
| `containsKey(String key)` | Whether the key exists; a `null` `key` throws `NullPointerException`. |
| `size()` | Number of values. |
| `keySet()` | Read-only set of names (`Set.copyOf`, order not guaranteed). |
| `forEach(Consumer<Value> consumer)` | Runs the action on every value; a `null` `consumer` throws `NullPointerException`. |
| `toCode()` | Returns the Block as a JSON string; nested Blocks are written recursively. |

`equals` compares the name and all values, `hashCode` is based on both, and `toString` outputs the name and values.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
