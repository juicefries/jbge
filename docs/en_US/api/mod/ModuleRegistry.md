# Module Registry

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleRegistry.md)

Mod content is registered in registries, which use `Identifier` as the key. A registry is a tree: each node is a `RegistryKey`, itself a table keyed by `Identifier`.

## Identifier

An `Identifier` has the form `namespace:path`:

- `namespace` identifies the mod; only lower-case letters, digits, underscores, dots and dashes are allowed.
- `path` identifies content inside the mod and must not be blank.

```java
Identifier id = Identifier.withNamespace("example-mod", "example_item");
Identifier fallback = Identifier.withDefaultNamespace("example_item");
```

`withDefaultNamespace` uses the default namespace `jbge`. See [Identifier](../core/api/Identifier.md) for details.

## Core registry

The core module's root is `Registries.ROOT`, with identifier `jbge:root`. These child tables are predefined:

| Constant | Content | Identifier |
| --- | --- | --- |
| `Registries.BLOCK` | `Block` | `jbge:block` |
| `Registries.BLOCK_GROUP` | `BlockGroup` | `jbge:block_group` |
| `Registries.BLOCK_STATE_GROUP` | `BlockStateGroup` | `jbge:block_state_group` |
| `Registries.BLOCK_MODEL` | `BlockModel` | `jbge:block_model` |
| `Registries.LANGUAGE_TYPE` | `LanguageType` | `jbge:language_type` |
| `Registries.LANGUAGE_PROVIDER` | `LanguageProvider` | `jbge:language_provider` |
| `Registries.INVOKE` | `Invoke` | `jbge:invoke` |

Mods may register directly into these tables during initialization, or use `Registries.childToRootRegistry(String path)` / `childToRootRegistry(Identifier)` to create and register a custom child table under `ROOT`. Calling with the same path twice throws `IllegalStateException` because of the duplicate key:

```java
public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        RegistryKey<String> items = Registries.childToRootRegistry("example_items");
        items.register(Identifier.withNamespace("example-mod", "example_item"), "example_item");
    }
}
```

`RegistryKey` provides:

- `register(Identifier, T)`: registers and returns the value; a duplicate key or locked table throws `IllegalStateException`.
- `register(Registrable<T>)`: registers using the object's own identifier.
- `get(Identifier)` / `get(Registrable<T>)`: returns `null` when absent.
- `getOrDefault(Identifier, T)` / `getOrDefault(Registrable<T>, T)`: returns the fallback when absent.
- `contains(Identifier)` / `contains(Registrable<T>)`: whether registered; `null` is treated as absent.
- `size()`, `isEmpty()`, `isNonEmpty()`: count and emptiness checks.
- `entrySet()`: read-only live view.
- `getIdentifier()`, `getParent()`: current table identifier and parent.
- `lockout()`, `isLockout()`: permanent lock and lock-state query; the old `freeze()` / `isFrozen()` were removed.

See [RegistryKey](../core/api/RegistryKey.md) for details.

## Client registries

Client-only content uses the independent `ClientRegistries`, whose root is `jbge-client:root` and which is not under `Registries.ROOT`. The predefined tables are:

| Constant | Type | Identifier |
| --- | --- | --- |
| `CONFIG_GROUP` | `RegistryKey<ConfigGroup>` | `jbge-client:config_group` |
| `PUBLISHER` | `RegistryKey<Publisher>` | `jbge-client:publisher` |
| `FUNCTION` | `RegistryKey<Function>` | `jbge-client:function` |
| `HOST` | `RegistryKey<Host>` | `jbge-client:host` |

It also provides `ClientRegistries.child(String path)` to create child tables in the client namespace. See [ClientRegistries](../client/api/ClientRegistries.md) for details.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
