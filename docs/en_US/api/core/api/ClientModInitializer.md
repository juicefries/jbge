# ClientModInitializer

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ClientModInitializer.md)

`cn.jbge.api.ClientModInitializer`

Client entry point interface; a functional interface extending `Initializer`.

```java
void onInitialize();
```

The entry class must be a `public`, non-abstract class with a public no-argument constructor, and be declared in `entrypoints.client` of `mod.json`. Only a client host runs this phase. See [Module Entrypoints](../../mod/ModuleEntrypoints.md) for timing; the server counterpart is [ServerModInitializer](ServerModInitializer.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
