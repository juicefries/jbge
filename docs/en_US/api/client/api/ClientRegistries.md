# ClientRegistries

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/ClientRegistries.md)

`cn.jbge.client.api.ClientRegistries`

The client-only registry tree, separate from the core [Registries](../../core/api/Registries.md).

## Constants

| Constant | Value / Type | Description |
| --- | --- | --- |
| `CLIENT_DEFAULT_NAMESPACE` | `"jbge-client"` | Default client namespace. |
| `ROOT` | `RegistryKey<RegistryKey<?>>` | Root, identifier `jbge-client:root`. |
| `CONFIG_GROUP` | `RegistryKey<ConfigGroup>` | Identifier `jbge-client:config_group`. |
| `PUBLISHER` | `RegistryKey<Publisher>` | Identifier `jbge-client:publisher`. |
| `FUNCTION` | `RegistryKey<Function>` | Identifier `jbge-client:function`. |
| `HOST` | `RegistryKey<Host>` | Identifier `jbge-client:host`. |

## Child tables

`child(String path)` creates and registers a child table using the `jbge-client` namespace and `ROOT` as its parent, then returns the table. A `null` `path` throws `NullPointerException`; registering the same path again throws `IllegalStateException`.

```java
RegistryKey<ConfigGroup> group = ClientRegistries.CONFIG_GROUP;
RegistryKey<Function> function = ClientRegistries.FUNCTION;
RegistryKey<Host> host = ClientRegistries.HOST;
```

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
