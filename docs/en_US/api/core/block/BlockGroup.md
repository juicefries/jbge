# BlockGroup

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/BlockGroup.md)

`cn.jbge.block.BlockGroup` (implements `Iterable<Block>`, `Copyable`, `Registrable<BlockGroup>`, `Lockable`, `Serializable`)

An insertion-ordered collection of blocks indexed by identifier. Duplicate identifiers are ignored, keeping the first block added. Reads are lock-free; writes synchronize on an internal write lock; write operations after locking throw `IllegalStateException`.

## Fields and constructors

- `public final Identifier identifier`: group identifier.
- `new BlockGroup(Identifier identifier)`: creates an empty unlocked group; `null` throws `NullPointerException`.
- `new BlockGroup(Identifier identifier, Collection<? extends Block> blocks)`: adds initial blocks in collection iteration order, ignoring duplicate identifiers; any `null` argument or element throws `NullPointerException`.

## Writing

| Method | Description |
| --- | --- |
| `add(Block block)` | Adds a block; returns `false` if an identifier already exists, otherwise `true`; `null` throws `NullPointerException`; locked throws `IllegalStateException`. |
| `addAll(Collection<? extends Block> blocks)` | Adds each block; returns `true` if any was added; a `null` collection/element throws `NullPointerException`; locked throws `IllegalStateException`. |

## Querying and iteration

| Method | Description |
| --- | --- |
| `get(Identifier identifier)` | Gets by identifier or returns `null`; `null` throws `NullPointerException`. |
| `get(int index)` | Gets the block at `index` in insertion order; out of range throws `IndexOutOfBoundsException`. |
| `contains(Identifier identifier)` | Whether it exists; `null` returns `false`. |
| `size()` / `isEmpty()` / `isNonEmpty()` | Count, empty check, non-empty check. |
| `iterator()` | Iterates blocks in insertion order with an unmodifiable iterator. |
| `copy()` | Returns a new unlocked group with the same content and order. |
| `getIdentifier()` / `quote()` / `oneself()` | Group identifier; `quote()` returns `this`; `oneself()` returns itself as `Registrable`. |
| `lockout()` / `isLockout()` | Permanently locks / queries lock state. |

`equals` and `hashCode` compare the identifier and ordered blocks, not the lock state. `toString()` returns identifier, block count and lock state.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
