# BlockGroup

若需要英文版请见 [English](/docs/en_US/api/core/block/BlockGroup.md)

`cn.jbge.block.BlockGroup`（实现 `Iterable<Block>`、`Copyable`、`Registrable<BlockGroup>`、`Lockable`、`Serializable`）

按标识符索引、保持插入顺序的方块集合。重复标识符会被忽略，先加入的方块保留。读取不加锁，写入在内部写锁上同步；锁定后写操作抛 `IllegalStateException`。

## 字段与构造

- `public final Identifier identifier`：组标识符。
- `new BlockGroup(Identifier identifier)`：新建空且未锁定的组；`identifier` 为 `null` 抛 `NullPointerException`。
- `new BlockGroup(Identifier identifier, Collection<? extends Block> blocks)`：按集合迭代顺序加入初始方块，重复标识符忽略；任一参数或其中元素为 `null` 抛 `NullPointerException`。

## 写入

| 方法 | 说明 |
| --- | --- |
| `add(Block block)` | 加入方块；已存在同标识符返回 `false`，成功返回 `true`；`block` 为 `null` 抛 `NullPointerException`；已锁定抛 `IllegalStateException`。 |
| `addAll(Collection<? extends Block> blocks)` | 逐个加入；任一方块被加入时返回 `true`；集合或元素为 `null` 抛 `NullPointerException`；已锁定抛 `IllegalStateException`。 |

## 查询与遍历

| 方法 | 说明 |
| --- | --- |
| `get(Identifier identifier)` | 按标识符取方块，不存在返回 `null`；`identifier` 为 `null` 抛 `NullPointerException`。 |
| `get(int index)` | 按插入顺序取第 `index` 个方块，越界抛 `IndexOutOfBoundsException`。 |
| `contains(Identifier identifier)` | 是否存在；`null` 返回 `false`。 |
| `size()` / `isEmpty()` / `isNonEmpty()` | 数量、是否为空、是否非空。 |
| `iterator()` | 按插入顺序迭代方块，返回不可修改的迭代器。 |
| `copy()` | 返回一个未锁定的新组，内容与顺序相同。 |
| `getIdentifier()` / `quote()` / `oneself()` | 组标识符；`quote()` 返回 `this`；`oneself()` 返回自身作为 `Registrable`。 |
| `lockout()` / `isLockout()` | 永久锁定 / 查询锁定状态。 |

`equals` 与 `hashCode` 比较标识符和内部有序方块，不比较锁定状态；`toString()` 返回带标识符、方块数量和锁定状态的描述。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
