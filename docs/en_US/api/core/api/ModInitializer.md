# ModInitializer

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ModInitializer.md)

`cn.jbge.api.ModInitializer`

Main entry point interface; a functional interface.

```java
void onInitialize();
```

The entry class must be a `public`, non-abstract class with a public no-argument constructor, and be declared in `entrypoints.main` of `mod.json`. The `main` entry runs on both the client and the server and before `client` / `server` entry points. See [Module Entrypoints](../../mod/ModuleEntrypoints.md) for timing, [ClientModInitializer](ClientModInitializer.md) for the client entry point and [ServerModInitializer](ServerModInitializer.md) for the server entry point.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
