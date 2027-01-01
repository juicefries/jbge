# ServerModInitializer

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ServerModInitializer.md)

`cn.jbge.api.ServerModInitializer`

The server entry point interface; it extends `Initializer` and is a functional interface.

```java
@FunctionalInterface
public interface ServerModInitializer extends Initializer {

    void onInitialize();
}
```

The entry class must be a `public`, non-abstract class with a public no-argument constructor, and be declared in `entrypoints.server` of `mod.json`. Only a server host (dedicated server) runs this phase. See [Module Entrypoints](../../mod/ModuleEntrypoints.md) for timing.

Compare with the client entry point: [ClientModInitializer](ClientModInitializer.md); for the entry point that runs on both sides, see [ModInitializer](ModInitializer.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
