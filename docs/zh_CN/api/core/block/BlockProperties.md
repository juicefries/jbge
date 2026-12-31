# BlockProperties

若需要英文版请见 [English](/docs/en_US/api/core/block/BlockProperties.md)

`cn.jbge.block.BlockProperties`（实现 `Lockable`、`Copyable`、`Serializable`）

方块属性的可变集合，按“属性组 `Identifier` → 属性键 `String` → [Properties](../api/Properties.md)”三层保存。可通过 `put` 的多种重载写入 `int`、`float`、`boolean`、`String` 或 `Properties`。锁定后的写操作抛 `IllegalStateException`；读取不加锁，全部写操作在内部写锁上同步。

## 创建与快照

| 方法 | 说明 |
| --- | --- |
| `new BlockProperties()` / `BlockProperties.of()` | 新建空且未锁定的属性集合。 |
| `BlockProperties.lockoutOf()` | 新建空且已锁定的属性集合。 |
| `BlockProperties.getRegularBlockProperties()` | 返回已锁定的常规完整方块属性：组 `jbge:regular_block_properties` 下 `replaceable=false`、`transparent=false`、`collidable=true`、`complete=true`。 |
| `copy()` | 返回内容相同、未锁定的副本。 |
| `getSheet()` | 返回内部 `Sheet<Identifier, String, Properties>` 的副本。 |

## 写入

| 方法 | 说明 |
| --- | --- |
| `put(Identifier id, String key, Properties properties)` | 放入一个 `Properties`，返回同键旧值，没有则为 `null`。 |
| `put(Identifier id, String key, int integer)` / `(..., boolean bool)` / `(..., float floating)` / `(..., String string)` | 对应类型的便捷重载。 |
| `putGroup(Identifier identifier, Map<String, Properties> map)` | 以整个映射设置一个属性组。 |
| `putAll(Sheet<Identifier, String, Properties> sheet)` | 把 Sheet 中的所有项写入。 |
| `putAll(BlockProperties blockProperties)` | 把另一个属性集合中的项写入。 |

写入时 `id`、`key` 与值不能为 `null`（否则 `NullPointerException`）；当前集合已锁定则抛 `IllegalStateException`。`putGroup` 与 `putAll` 的详细参数约束见源码 Javadoc。

## 查询

| 方法 | 说明 |
| --- | --- |
| `get(Identifier identifier, String key)` | 取值，不存在返回 `null`。 |
| `contains(Identifier identifier)` | 属性组是否存在；`identifier` 为 `null` 返回 `false`。 |
| `contains(Identifier identifier, String key)` | 组和键是否同时存在；`null` 参数返回 `false`。 |
| `keys(Identifier identifier)` | 组内键集合；组不存在返回空集合；`identifier` 为 `null` 抛 `NullPointerException`。 |
| `entrySet(Identifier identifier)` | 组内全部键值对，按原键顺序快照；不存在返回空集合。 |
| `getIdentifiers()` | 所有属性组的标识符集合。 |

## 移除与锁定

- `remove(Identifier identifier, String key)`：移除单个属性，返回旧值或 `null`。
- `remove(Identifier identifier)`：移除整个属性组，返回被移除的键值对集合（`entrySet` 快照）。
- `clear()`：清空全部属性组。
- 以上写操作在锁定时抛 `IllegalStateException`，identifier/key 为 `null` 抛 `NullPointerException`。
- `lockout()` 永久锁定；`isLockout()` 查询；`checkLockout()` 已锁定时抛异常；`checkNotLocked()` 未锁定时抛异常。

## 文本输出

| 方法 | 说明 |
| --- | --- |
| `toCode()` | 多行、4 空格缩进的 JSON 风格文本，形如 `"jbge:regular_block_properties" : { ... }`，便于日志查看。 |
| `toJsonCode()` | 紧凑单行 JSON，无换行和缩进，形如 `{"jbge:regular_block_properties":{"replaceable":true,...}}`。 |

两者都通过 `copy()` 与公开读取 API 生成；字符串和键会做 JSON 转义；浮点值必须是有限值，否则抛 `IllegalArgumentException`。`toString()` 返回 `BlockProperties{lockout=..., code=...}`（使用紧凑输出）。`equals`/`hashCode` 比较锁定状态、Sheet 与写锁。

## 从资源文件加载

```java
BlockProperties properties = BlockProperties.loadFromFile(identifier);
BlockProperties strict = BlockProperties.loadFromFile(identifier, defaultConfig);
```

- 资源路径：`/data/<namespace>/block/properties/<path>.json`。
- 顶层必须是 JSON 对象；每个属性组必须是 JSON 对象；属性值只能是布尔、整数、浮点数或字符串，不能是数组、对象或 `null`。
- 数字文本含 `.`、`e` 或 `E` 时按 `Float` 解析，要求有限；否则按 `Integer` 解析（超出 `int` 范围视为无效）。
- 加载成功后返回已锁定的属性集合。
- 文件缺失、不可读、格式错误或内容无效时不抛异常，而是返回传入的 `defaultConfig`（两参数重载）或常规方块属性（单参数重载）。`identifier` 为 `null` 抛 `NullPointerException`；两参数重载的 `defaultConfig` 为 `null` 也抛 `NullPointerException`。

内置 `air`、`grass`、`dirt`、`model_placeholder_block` 的属性文件位于核心资源目录下；未提供文件时会回退到常规方块属性。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
