# 模组注册表

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleRegistry.md)

模组内容通过注册表登记，注册表以 `Identifier` 作为键。注册表是一棵树：每个节点是一个 `RegistryKey`，本身也是一张以 `Identifier` 为键的表。

## Identifier

`Identifier` 的格式为 `namespace:path`：

- `namespace` 标识模组，只允许小写字母、数字、下划线、点和短横线。
- `path` 标识模组内的内容，不能为空白。

```java
Identifier id = Identifier.withNamespace("example-mod", "example_item");
Identifier fallback = Identifier.withDefaultNamespace("example_item");
```

`withDefaultNamespace` 使用默认命名空间 `java-block-game-engine`。完整说明见 [Identifier](../core/api/Identifier.md)。

## 核心注册表

核心模块的根是 `Registries.ROOT`，标识符为 `java-block-game-engine:root`。

`Registries.child(String path)` 在 `ROOT` 下创建并登记一张子表，使用默认命名空间，返回该表；同一路径重复调用会因重复键抛 `IllegalStateException`。核心模块当前没有预置 `BLOCK`、`ITEM` 等具体内容表，需要时由模组在初始化阶段自行创建：

```java
public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        RegistryKey<String> items = Registries.child("example_items");
        items.register(Identifier.withNamespace("example-mod", "example_item"), "example_item");
    }
}
```

`RegistryKey` 提供：

- `register(Identifier, T)`：登记，返回该值；重复键或表已冻结时抛 `IllegalStateException`。
- `register(Registrable<T>)`：用对象自己的标识符登记。
- `get(Identifier)`：取不到返回 `null`。
- `getOrDefault(Identifier, T)`：取不到返回兜底值。
- `contains(Identifier)`：是否存在。
- `size()`：条目数。
- `entrySet()`：只读视图。
- `getIdentifier()`、`getParent()`：当前表的标识符与父表。

`freeze()`、`isFrozen()` 已标记弃用，当前不要求调用。完整说明见 [RegistryKey](../core/api/RegistryKey.md)。

## 客户端注册表

客户端专属内容使用独立的 `ClientRegistries`，根为 `jbge-client:root`，不挂在 `Registries.ROOT` 下。当前预置：

| 常量 | 类型 | 标识符 |
| --- | --- | --- |
| `CONFIG_GROUP` | `RegistryKey<ConfigGroup>` | `jbge-client:config_group` |
| `PUBLISHER` | `RegistryKey<Publisher>` | `jbge-client:publisher` |
| `FUNCTION` | `RegistryKey<Function>` | `jbge-client:function` |
| `HOST` | `RegistryKey<Host>` | `jbge-client:host` |

它也提供 `ClientRegistries.child(String path)` 创建客户端命名空间下的子表。详见 [ClientRegistries](../client/api/ClientRegistries.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
