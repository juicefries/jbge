# 模组注册表

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleRegistry.md)

## 简介

模组内容（方块、物品、实体等）通过注册表登记，注册表以`Identifier`作为键。

注册表本身也是一棵树：根注册表`Registries.ROOT`下面挂着一张张具体的表。

## Identifier

`Identifier`的格式为`namespace:path`：

* `namespace`标识模组，只允许小写字母、数字、下划线、点和短横线。
* `path`标识模组内的内容，不能为空。

````java
Identifier id = Identifier.withNamespace(MOD_ID, "example_block");
Identifier fallback = Identifier.withDefaultNamespace("example_block");
````

`withDefaultNamespace`使用引擎的默认命名空间`java-block-game-engine`。

## 注册内容

在主入口里通过`Registries.child`取得注册表，再用`register`登记：

注意：`Block`目前仍是空壳，下面示例在方块系统完成后才能直接编译运行。

````java
public final class ExampleMod implements ModInitializer {

    public final static String MOD_ID = "example-mod";

    @Override
    public void onInitialize() {
        Identifier id = Identifier.withNamespace(MOD_ID, "example_block");
        Block block = new Block(id);
        Registries.BLOCK.register(id, block);
    }

}
````

`RegistryKey`提供：

* `register(Identifier, T)` 登记，重复键会抛异常。
* `get(Identifier)` 取不到返回`null`。
* `getOrDefault(Identifier, T)` 取不到返回兜底值。
* `contains(Identifier)` 判断是否存在。
* `size()` 条目数量。
* `entrySet()` 只读视图。

`freeze()`目前仍处于预留状态，暂不要求调用。

## 客户端注册表

客户端专属内容使用`ClientRegistries`，它是一棵独立的根，与服务端注册表互不干扰：

* 根为`jbge-client:root`。
* `COMPONENT_TYPE` 组件类型表。
* `CLIENT_GAME_EVENT` 客户端游戏事件表。

服务端进程不会加载客户端模组，因此`ClientRegistries`在服务端不存在。
遍历`Registries.ROOT`也不会碰到客户端注册表。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-12
