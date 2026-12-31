# Registries

若需要英文版请见 [English](/docs/en_US/api/core/api/Registries.md)

`cn.jbge.api.Registries`

核心模块的注册表根。所有顶级注册表都是 `Registries.ROOT` 的子表，并在类初始化时创建。

## 根

`Registries.ROOT`：`RegistryKey<RegistryKey<?>>`，标识符为 `jbge:root`。

## 预置子表

| 常量 | 类型 | 标识符 | 内容 |
| --- | --- | --- | --- |
| `BLOCK` | `RegistryKey<Block>` | `jbge:block` | 方块 |
| `BLOCK_GROUP` | `RegistryKey<BlockGroup>` | `jbge:block_group` | 方块组 |
| `BLOCK_STATE_GROUP` | `RegistryKey<BlockStateGroup>` | `jbge:block_state_group` | 方块状态组 |
| `BLOCK_MODEL` | `RegistryKey<BlockModel>` | `jbge:block_model` | 方块模型 |
| `LANGUAGE_TYPE` | `RegistryKey<LanguageType>` | `jbge:language_type` | 语言类型 |
| `LANGUAGE_PROVIDER` | `RegistryKey<LanguageProvider>` | `jbge:language_provider` | 语言提供者 |
| `INVOKE` | `RegistryKey<Invoke>` | `jbge:invoke` | 可调用项 |

`BLOCK_STATE_GROUP` 与 `LANGUAGE_PROVIDER` 在静态初始化块中赋值，声明顺序与初始化顺序一致。

## 创建子表

`Registries.childToRootRegistry(Identifier identifier)` 在 `ROOT` 下创建并登记一张子表；`childToRootRegistry(String path)` 使用默认命名空间 `jbge` 把 `path` 转为标识符后调用前者。

- 传入的 `identifier` 或 `path` 为 `null` 抛 `NullPointerException`。
- 同一标识符重复登记会在 `ROOT.register` 抛出 `IllegalStateException`。
- 自定义顶级表时也可以在初始化阶段调用它们。

```java
RegistryKey<String> items = Registries.childToRootRegistry("example_items");
items.register(Identifier.withNamespace("example-mod", "rusty_sword"), "rusty_sword");
```

`Registries` 本身不提供旧版的 `child(...)` 方法。客户端专属注册表使用独立的 [ClientRegistries](../../client/api/ClientRegistries.md)，不挂在 `Registries.ROOT` 下。

## 内置内容

`JavaBlockGameEngine.onInitialize()` 当前会登记 `jbge:empty`、`jbge:complete` 两个基础模型，`jbge:air`、`jbge:grass`、`jbge:model_placeholder_block`、`jbge:dirt` 四个方块，`jbge:zh_cn`、`jbge:en_us` 两种语言类型以及一个基础语言提供者 `jbge:language_provider`。内置内容的具体含义见各模块文档。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
