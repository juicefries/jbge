# ClientRegistries

若需要英文版请见 [English](/docs/en_US/api/client/api/ClientRegistries.md)

`cn.jbge.client.api.ClientRegistries`

客户端专属的注册表树，与核心的 [Registries](../../core/api/Registries.md) 分开。

## 常量

| 常量 | 值 / 类型 | 说明 |
| --- | --- | --- |
| `CLIENT_DEFAULT_NAMESPACE` | `"jbge-client"` | 客户端默认命名空间。 |
| `ROOT` | `RegistryKey<RegistryKey<?>>` | 根，标识符 `jbge-client:root`。 |
| `CONFIG_GROUP` | `RegistryKey<ConfigGroup>` | 标识符 `jbge-client:config_group`。 |
| `PUBLISHER` | `RegistryKey<Publisher>` | 标识符 `jbge-client:publisher`。 |
| `FUNCTION` | `RegistryKey<Function>` | 标识符 `jbge-client:function`。 |
| `HOST` | `RegistryKey<Host>` | 标识符 `jbge-client:host`。 |

## 子表

`child(String path)` 用 `jbge-client` 命名空间和 `ROOT` 作为父节点创建并登记一张子表，返回该表。`path` 为 `null` 抛 `NullPointerException`；同一路径重复登记会抛 `IllegalStateException`。

```java
RegistryKey<ConfigGroup> group = ClientRegistries.CONFIG_GROUP;
RegistryKey<Function> function = ClientRegistries.FUNCTION;
RegistryKey<Host> host = ClientRegistries.HOST;
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
