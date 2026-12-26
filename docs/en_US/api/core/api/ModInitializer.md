# ModInitializer

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ModInitializer.md)

`cn.jbge.api.ModInitializer`

Main entry point interface; a functional interface.

```java
void onInitialize();
```

The entry class must be a `public`, non-abstract class with a public no-argument constructor, and be declared in `entrypoints.main` of `mod.json`. The `main` entry runs on both the client and the server. See [Module Entrypoints](../../mod/ModuleEntrypoints.md) for timing.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
