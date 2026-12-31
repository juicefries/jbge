# Identifier

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Identifier.md)

`cn.jbge.api.Identifier` (implements `WithIdentifier`, `Serializable`)

A namespaced identifier in the form `namespace:path`. Instances are immutable and used as registry keys for mod content.

## Constants

- `DEFAULT_NAMESPACE` = `"jbge"`
- `DEFAULT_SEPARATOR` = `":"`
- `ALLOWED_NAMESPACE_CHARACTERS` = `"[a-z0-9_.-]"`

## Creation

| Method | Description |
| --- | --- |
| `Identifier.withNamespace(String namespace, String path)` | Creates an identifier with the given namespace. |
| `Identifier.withDefaultNamespace(String path)` | Uses the default namespace `jbge`. |

- A `null` `namespace` or `path` throws `NullPointerException`.
- The namespace must not be blank and every character must match `[a-z0-9_.-]`; otherwise `IllegalArgumentException`.
- The path must not be blank; there are currently no other character restrictions.

```java
Identifier id = Identifier.withNamespace("example-mod", "example_block");
Identifier core = Identifier.withDefaultNamespace("root");
```

## Reading

| Method | Description |
| --- | --- |
| `id()` | Returns the namespace (not the path). |
| `path()` | Returns the path. |
| `toString()` | Returns `namespace:path`. |
| `getIdentifier()` | Returns a newly constructed identifier with the same content; deprecated. |

`equals` and `hashCode` are based on `namespace` and `path`; instances are serializable.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
