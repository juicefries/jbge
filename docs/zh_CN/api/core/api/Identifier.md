# Identifier

若需要英文版请见 [English](/docs/en_US/api/core/api/Identifier.md)

`cn.jbge.api.Identifier`

命名空间标识符，格式为 `namespace:path`。实例不可变。

## 常量

- `DEFAULT_NAMESPACE` = `"java-block-game-engine"`
- `DEFAULT_SEPARATOR` = `":"`
- `ALLOWED_NAMESPACE_CHARACTERS` = `"[a-z0-9_.-]"`

## 创建

| 方法 | 说明 |
| --- | --- |
| `Identifier.withNamespace(String namespace, String path)` | 用指定命名空间创建。 |
| `Identifier.withDefaultNamespace(String path)` | 使用默认命名空间创建。 |

- `namespace`、`path` 为 `null` 时抛 `NullPointerException`。
- `namespace` 不能为空白，且每个字符都必须匹配 `[a-z0-9_.-]`，否则抛 `IllegalArgumentException`。
- `path` 不能为空白，当前没有其他字符限制。

```java
Identifier id = Identifier.withNamespace("example-mod", "example_block");
Identifier core = Identifier.withDefaultNamespace("root");
```

## 读取

| 方法 | 说明 |
| --- | --- |
| `id()` | 返回命名空间（不是路径）。 |
| `path()` | 返回路径。 |
| `toString()` | 返回 `namespace:path`。 |

`equals` 和 `hashCode` 基于 `namespace` 与 `path`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
