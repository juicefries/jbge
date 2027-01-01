# ClientModInitializer

若需要英文版请见 [English](/docs/en_US/api/core/api/ClientModInitializer.md)

`cn.jbge.api.ClientModInitializer`

客户端入口接口，函数式接口，继承 `Initializer`。

```java
void onInitialize();
```

入口类需要是 `public`、非抽象类，并提供公开无参构造；在 `mod.json` 的 `entrypoints.client` 中声明。只有客户端宿主会执行该阶段，执行时机见[模组入口点](../../mod/ModuleEntrypoints.md)。服务端对应入口见 [ServerModInitializer](ServerModInitializer.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
