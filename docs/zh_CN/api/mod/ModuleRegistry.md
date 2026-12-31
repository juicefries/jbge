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

`withDefaultNamespace` 使用默认命名空间 `jbge`。完整说明见 [Identifier](../core/api/Identifier.md)。

## 核心注册表

核心模块的根是 `Registries.ROOT`，标识符为 `jbge:root`。核心已经预置下列子表：

| 常量 | 内容 | 标识符 |
| --- | --- | --- |
| `Registries.BLOCK` | `Block` | `jbge:block` |
| `Registries.BLOCK_GROUP` | `BlockGroup` | `jbge:block_group` |
| `Registries.BLOCK_STATE_GROUP` | `BlockStateGroup` | `jbge:block_state_group` |
| `Registries.BLOCK_MODEL` | `BlockModel` | `jbge:block_model` |
| `Registries.LANGUAGE_TYPE` | `LanguageType` | `jbge:language_type` |
| `Registries.LANGUAGE_PROVIDER` | `LanguageProvider` | `jbge:language_provider` |
| `Registries.INVOKE` | `Invoke` | `jbge:invoke` |

模组可以在初始化阶段直接向这些表登记，或使用 `Registries.childToRootRegistry(String path)` / `childToRootRegistry(Identifier)` 在 `ROOT` 下创建并登记自定义子表。同一路径重复调用会因重复键抛 `IllegalStateException`：

```java
public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        RegistryKey<String> items = Registries.childToRootRegistry("example_items");
        items.register(Identifier.withNamespace("example-mod", "example_item"), "example_item");
    }
}
```

`RegistryKey` 提供：

- `register(Identifier, T)`：登记，返回该值；重复键或表已锁定抛 `IllegalStateException`。
- `register(Registrable<T>)`：用对象自己的标识符登记。
- `get(Identifier)` / `get(Registrable<T>)`：取不到返回 `null`。
- `getOrDefault(Identifier, T)` / `getOrDefault(Registrable<T>, T)`：取不到返回兜底值。
- `contains(Identifier)` / `contains(Registrable<T>)`：是否存在；`null` 按不存在处理。
- `size()`、`isEmpty()`、`isNonEmpty()`：条目数与空判断。
- `entrySet()`：只读实时视图。
- `getIdentifier()`、`getParent()`：当前表的标识符与父表。
- `lockout()`、`isLockout()`：永久锁定与查询锁定状态；旧版的 `freeze()` / `isFrozen()` 已移除。

完整说明见 [RegistryKey](../core/api/RegistryKey.md)。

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

##### 日期-2026-12-31
