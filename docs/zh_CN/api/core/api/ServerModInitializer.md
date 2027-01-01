# ServerModInitializer

若需要英文版请见 [English](/docs/en_US/api/core/api/ServerModInitializer.md)

`cn.jbge.api.ServerModInitializer`

服务端入口接口，继承 `Initializer`，函数式接口。

```java
@FunctionalInterface
public interface ServerModInitializer extends Initializer {

    void onInitialize();
}
```

入口类需要是 `public`、非抽象类，并提供公开无参构造；在 `mod.json` 的 `entrypoints.server` 中声明。只有服务端宿主（物理服务端）会执行该阶段，执行时机见[模组入口点](../../mod/ModuleEntrypoints.md)。

与客户端入口对照：[ClientModInitializer](ClientModInitializer.md)；两端都会执行的入口见 [ModInitializer](ModInitializer.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
