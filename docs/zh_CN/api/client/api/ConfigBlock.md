# ConfigBlock

若需要英文版请见 [English](/docs/en_US/api/client/api/ConfigBlock.md)

`cn.jbge.client.api.ConfigGroup.Block`（实现 `Lockable`、`Copyable`）

有名字的配置值集合，名称保存在公开字段 `name` 中。值以名称为键保存。

## 创建

| 方法 | 说明 |
| --- | --- |
| `new Block(String name)` | `name` 为 `null` 抛 `NullPointerException`。 |
| `new Block()` | 已弃用；名称为 `UntitledBlock`。 |
| `Block.build(String name)` | 已弃用；等价于构造器。 |
| `Block.build()` | 已弃用；等价于 `new Block()`。 |
| `Block.buildExpectedTemplateBlock()` | 名称为 `ExpectedTemplate` 的空 Block。 |
| `Block.buildReadCacheBlock()` | 名称为 `ReadCache` 的空 Block。 |
| `Block.buildModifyCacheBlock()` | 名称为 `ModifyCache` 的空 Block。 |

`getName()` 返回 `name`。

## 锁定

- `lockout()`：把 Block 标记为已锁定，之后所有写操作抛 `IllegalStateException`。锁定不可撤销。
- `isLockout()`：是否已锁定。
- `checkLockout()`：已锁定时抛 `IllegalStateException`。
- `checkNotLocked()`：**未**锁定时抛 `IllegalStateException`。名字与 `checkLockout()` 的方向相反，按实际行为使用。
- `copy()`：复制出一个**未锁定**的新 Block，名称相同；其中嵌套 Block 的副本会被锁定。

把 Block 作为 `Value.block` 加入其它 Block 时，该 Block 必须已锁定。

## 写入

写操作都会先检查当前 Block 尚未锁定，并返回同名旧值：

| 方法 | 说明 |
| --- | --- |
| `put(Value value)` | 写入一个 Value。`value` 为 `null` 抛 `NullPointerException`。 |
| `put(String key, Number number)` | 写入数字。`key` 或 `number` 为 `null` 抛 `NullPointerException`。 |
| `put(String key, boolean bool)` | 写入布尔值。`key` 为 `null` 抛 `NullPointerException`。 |
| `put(String key, String string)` | 写入字符串。`key` 或 `string` 为 `null` 抛 `NullPointerException`。 |
| `put(Block block)` | 以 `block.name` 为键写入嵌套 Block；`block` 必须已锁定。 |
| `put(String key, Block block)` | 已弃用；以指定键写入嵌套 Block；`block` 必须已锁定。 |
| `put(String key)` | 写入空值（`Value.nullptr(key)`），标记为 `NotRecommended`。 |
| `putAll(Block block)` | 把 `block` 中的值逐个写入；`block` 及其嵌套 Block 会被复制，嵌套副本会被锁定。`block` 为 `null` 抛 `NullPointerException`。 |
| `clear()` | 清空。 |

没有旧值时，返回值是名称为该键的 null 值（`Value.nullptr(key)`），不是 Java `null`。

## 读取

| 方法 | 说明 |
| --- | --- |
| `get(String key)` | 返回值；键不存在时返回 `Value.nullptr(key)`；`key` 为 `null` 抛 `NullPointerException`。 |
| `containsKey(String key)` | 是否存在该键；`key` 为 `null` 抛 `NullPointerException`。 |
| `size()` | 值的数量。 |
| `keySet()` | 只读的名称集合（`Set.copyOf`，不保证顺序）。 |
| `forEach(Consumer<Value> consumer)` | 对每个值执行操作；`consumer` 为 `null` 抛 `NullPointerException`。 |
| `toCode()` | 返回该 Block 的 JSON 字符串；嵌套 Block 递归输出。 |

`equals` 比较名称和全部值，`hashCode` 基于两者，`toString` 输出名称和值。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
