# ModLoader

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ModLoader.md)

`cn.jbge.api.ModLoader`

Mod loader interface.

```java
List<ModInfo> load(AssetsManager assets, Path home);
```

Reads resources through `assets`, with `home` as the runtime directory, and returns mod information in load order. Throws `RuntimeException` when loading fails.

See [Module Loader](../../mod/ModuleLoader.md) for the default desktop loader and its loading rules.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
