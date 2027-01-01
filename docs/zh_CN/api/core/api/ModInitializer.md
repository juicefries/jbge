# ModInitializer

若需要英文版请见 [English](/docs/en_US/api/core/api/ModInitializer.md)

`cn.jbge.api.ModInitializer`

主入口接口，函数式接口。

```java
void onInitialize();
```

入口类需要是 `public`、非抽象类，并提供公开无参构造；在 `mod.json` 的 `entrypoints.main` 中声明。客户端和服务端都会执行 `main` 入口，且先于 `client` / `server` 入口执行，执行时机见[模组入口点](../../mod/ModuleEntrypoints.md)。客户端入口见 [ClientModInitializer](ClientModInitializer.md)，服务端入口见 [ServerModInitializer](ServerModInitializer.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
