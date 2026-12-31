# BlockStateGroup

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/BlockStateGroup.md)

`cn.jbge.block.BlockStateGroup` (implements `Iterable<BlockState>`, `Copyable`, `Registrable<BlockStateGroup>`, `Lockable`, `Serializable`)

An insertion-ordered collection of block states indexed by the identifier of the state's owning block. Duplicate block identifiers are ignored, keeping the first state added. Reads are lock-free; writes synchronize on an internal write lock; write operations after locking throw `IllegalStateException`.

## Fields and constructors

- `public final Identifier identifier`: group identifier.
- `new BlockStateGroup(Identifier identifier)`: creates an empty unlocked group; `null` throws `NullPointerException`.
- `new BlockStateGroup(Identifier identifier, Collection<? extends BlockState> states)`: adds initial states in collection iteration order, ignoring duplicate block identifiers; any `null` argument or element throws `NullPointerException`.

## Writing

| Method | Description |
| --- | --- |
| `add(BlockState state)` | Adds a state; returns `false` if the owning block identifier already exists; `null` state throws `NullPointerException`; locked throws `IllegalStateException`. |
| `addAll(Collection<? extends BlockState> states)` | Adds each state; returns `true` if any was added; a `null` collection/element throws `NullPointerException`; locked throws `IllegalStateException`. |

## Querying and iteration

| Method | Description |
| --- | --- |
| `get(Identifier identifier)` | Gets a state by block identifier or returns `null`; `null` throws `NullPointerException`. |
| `get(int index)` | Gets the state at `index` in insertion order; out of range throws `IndexOutOfBoundsException`. |
| `contains(Identifier identifier)` | Whether a block identifier exists; `null` returns `false`. |
| `size()` / `isEmpty()` / `isNonEmpty()` | Count, empty check, non-empty check. |
| `iterator()` | Iterates states in insertion order with an unmodifiable iterator. |
| `copy()` | Returns a new unlocked group with the same content and order. |
| `getIdentifier()` / `quote()` / `oneself()` | Group identifier; `quote()` returns `this`; `oneself()` returns itself as `Registrable`. |
| `lockout()` / `isLockout()` | Permanently locks / queries lock state. |

`equals` and `hashCode` compare the identifier and ordered states, not the lock state. `toString()` returns identifier, state count and lock state.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
