# RegistryKey

若需要英文版请见 [English](/docs/en_US/api/core/api/RegistryKey.md)

`cn.jbge.api.RegistryKey<T>`

注册表中的一个表或节点。表以 `Identifier` 为键保存值，并记录自己的标识符和父表。

## 创建

```java
RegistryKey<String> table = RegistryKey.build(
        Identifier.withNamespace("example-mod", "example_table"), null);
```

`RegistryKey.build(Identifier identifier, RegistryKey<?> parent)`：`parent` 可以为 `null`，`identifier` 不能为 `null`。

## 登记

| 方法 | 说明 |
| --- | --- |
| `register(Identifier key, T value)` | 登记一个值，返回该值。键或值为 `null` 抛 `NullPointerException`；键已存在或表已冻结抛 `IllegalStateException`。 |
| `register(Registrable<T> val)` | 用 `val.getIdentifier()` 和 `val.quote()` 调用上面的方法。`val` 为 `null` 抛 `NullPointerException`。 |

## 查询

| 方法 | 说明 |
| --- | --- |
| `get(Identifier key)` | 取不到返回 `null`。 |
| `getOrDefault(Identifier key, T fallback)` | 取不到返回 `fallback`。 |
| `contains(Identifier key)` | 是否存在。 |
| `size()` | 条目数。 |
| `entrySet()` | 只读的 `Set<Map.Entry<Identifier, T>>` 视图。 |
| `getIdentifier()` | 本表的标识符。 |
| `getParent()` | 父表，根节点为 `null`。 |

## 冻结

`freeze()` 会把表标记为已冻结，之后的 `register` 抛 `IllegalStateException`；`isFrozen()` 返回冻结状态。两个方法都标记为 `@Deprecated`，当前不要求调用。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
