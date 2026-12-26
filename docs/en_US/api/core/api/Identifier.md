# Identifier

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Identifier.md)

`cn.jbge.api.Identifier`

A namespaced identifier in the form `namespace:path`. Instances are immutable.

## Constants

- `DEFAULT_NAMESPACE` = `"java-block-game-engine"`
- `DEFAULT_SEPARATOR` = `":"`
- `ALLOWED_NAMESPACE_CHARACTERS` = `"[a-z0-9_.-]"`

## Creation

| Method | Description |
| --- | --- |
| `Identifier.withNamespace(String namespace, String path)` | Creates an identifier with the given namespace. |
| `Identifier.withDefaultNamespace(String path)` | Creates an identifier with the default namespace. |

- A `null` `namespace` or `path` throws `NullPointerException`.
- `namespace` must not be blank, and every character must match `[a-z0-9_.-]`, otherwise `IllegalArgumentException` is thrown.
- `path` must not be blank; there are currently no other character restrictions.

```java
Identifier id = Identifier.withNamespace("example-mod", "example_block");
Identifier core = Identifier.withDefaultNamespace("root");
```

## Access

| Method | Description |
| --- | --- |
| `id()` | Returns the namespace (not the path). |
| `path()` | Returns the path. |
| `toString()` | Returns `namespace:path`. |

`equals` and `hashCode` are based on `namespace` and `path`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
