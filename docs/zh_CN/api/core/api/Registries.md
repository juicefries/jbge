# Registries

若需要英文版请见 [English](/docs/en_US/api/core/api/Registries.md)

`cn.jbge.api.Registries`

核心模块的注册表根。

## 根

`Registries.ROOT`：`RegistryKey<RegistryKey<?>>`，标识符为 `java-block-game-engine:root`。

## 子表

`Registries.child(String path)` 在 `ROOT` 下创建并登记一张子表，使用默认命名空间，返回该表。

- `path` 为 `null` 抛 `NullPointerException`。
- 同一路径重复调用会在 `ROOT` 登记时报 `IllegalStateException`（duplicate key）。

核心模块目前没有预置 `BLOCK`、`ITEM` 等具体内容表，需要时由模组在初始化阶段自行创建：

```java
RegistryKey<String> table = Registries.child("example_items");
table.register(Identifier.withNamespace("example-mod", "rusty_sword"), "rusty_sword");
```

客户端专属的注册表使用独立的 [ClientRegistries](../../client/api/ClientRegistries.md)，不挂在 `Registries.ROOT` 下。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
