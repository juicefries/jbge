# RegistryKey

若需要英文版请见 [English](/docs/en_US/api/core/api/RegistryKey.md)

`cn.jbge.api.RegistryKey<T>`（实现 `Registrable<RegistryKey<T>>`、`Lockable`、`Serializable`）

注册表中的一个表或节点。以 `Identifier` 为键保存值，并记录自己的标识符和父表。

## 创建

```java
RegistryKey<String> table = RegistryKey.build(
        Identifier.withNamespace("example-mod", "example_table"), null);
```

`RegistryKey.build(Identifier identifier, RegistryKey<?> parent)`：`parent` 可以为 `null`，`identifier` 不能为 `null`。创建出来的是空且未锁定的表。

## 登记

| 方法 | 说明 |
| --- | --- |
| `register(Identifier key, T value)` | 登记并返回该值。`key` 或 `value` 为 `null` 抛 `NullPointerException`；重复键或表已锁定抛 `IllegalStateException`。 |
| `register(Registrable<T> val)` | 用 `val.getIdentifier()` 与 `val.quote()` 调用上面的方法；`val` 为 `null` 抛 `NullPointerException`。 |

登记使用 `ConcurrentHashMap`，同一键不会被覆盖；第一次登记成功后锁定前的所有登记均保留。

## 查询

| 方法 | 说明 |
| --- | --- |
| `get(Identifier key)` | 取不到返回 `null`；`key` 为 `null` 抛 `NullPointerException`。 |
| `get(Registrable<T> registrable)` | 按对象标识符取值；`registrable` 为 `null` 抛 `NullPointerException`。 |
| `getOrDefault(Identifier key, T fallback)` | 取不到返回 `fallback`；`key` 为 `null` 抛 `NullPointerException`。 |
| `getOrDefault(Registrable<T> registrable, T fallback)` | 按对象标识符取值或返回 `fallback`；`registrable` 为 `null` 抛 `NullPointerException`。 |
| `contains(Identifier key)` | 是否存在；`null` 视为不存在并返回 `false`。 |
| `contains(Registrable<T> registrable)` | 按对象标识符判断是否存在；`null` 返回 `false`。 |
| `size()` / `isEmpty()` / `isNonEmpty()` | 条目数、是否为空、是否非空。 |
| `entrySet()` | 只读的实时视图 `Set<Map.Entry<Identifier, T>>`；修改视图或条目抛 `UnsupportedOperationException`。 |
| `getIdentifier()` | 本表的标识符。 |
| `getParent()` | 父表，根节点为 `null`。 |

## 锁定

`lockout()` 把表标记为已锁定，之后的 `register` 抛 `IllegalStateException`；锁定不可撤销，重复调用无额外效果。`isLockout()` 返回锁定状态。`checkLockout()` 在已锁定时抛异常，`checkNotLocked()` 在未锁定时抛异常。

## Registrable

`quote()` 返回 `this`；`oneself()` 返回 `this`（作为 `Registrable`）；因此子表可以直接用 `ROOT.register(child)` 登记。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
