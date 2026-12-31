# Registries

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registries.md)

`cn.jbge.api.Registries`

Root of the core module registries. Every top-level registry is a child of `Registries.ROOT` and is created during class initialization.

## Root

`Registries.ROOT`: `RegistryKey<RegistryKey<?>>`, identifier `jbge:root`.

## Built-in child registries

| Constant | Type | Identifier | Content |
| --- | --- | --- | --- |
| `BLOCK` | `RegistryKey<Block>` | `jbge:block` | Blocks |
| `BLOCK_GROUP` | `RegistryKey<BlockGroup>` | `jbge:block_group` | Block groups |
| `BLOCK_STATE_GROUP` | `RegistryKey<BlockStateGroup>` | `jbge:block_state_group` | Block state groups |
| `BLOCK_MODEL` | `RegistryKey<BlockModel>` | `jbge:block_model` | Block models |
| `LANGUAGE_TYPE` | `RegistryKey<LanguageType>` | `jbge:language_type` | Language types |
| `LANGUAGE_PROVIDER` | `RegistryKey<LanguageProvider>` | `jbge:language_provider` | Language providers |
| `INVOKE` | `RegistryKey<Invoke>` | `jbge:invoke` | Invokable entries |

`BLOCK_STATE_GROUP` and `LANGUAGE_PROVIDER` are assigned in a static initializer, in declaration order.

## Creating child registries

`Registries.childToRootRegistry(Identifier identifier)` creates a child table under `ROOT` and registers it there. `childToRootRegistry(String path)` converts `path` in the default namespace `jbge` and delegates to the former.

- A `null` identifier or path throws `NullPointerException`.
- Registering the same identifier twice causes `ROOT.register` to throw `IllegalStateException`.
- You can also call these helpers during initialization to add a custom top-level registry.

```java
RegistryKey<String> items = Registries.childToRootRegistry("example_items");
items.register(Identifier.withNamespace("example-mod", "rusty_sword"), "rusty_sword");
```

`Registries` no longer provides the old `child(...)` helper. Client-only registries use the separate [ClientRegistries](../../client/api/ClientRegistries.md) and are not children of `Registries.ROOT`.

## Built-in content

`JavaBlockGameEngine.onInitialize()` currently registers two base models (`jbge:empty`, `jbge:complete`), four blocks (`jbge:air`, `jbge:grass`, `jbge:model_placeholder_block`, `jbge:dirt`), two language types (`jbge:zh_cn`, `jbge:en_us`) and a base language provider (`jbge:language_provider`). See each module's docs for details.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
