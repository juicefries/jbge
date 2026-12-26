# Module Registry

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleRegistry.md)

Mod content is registered in registries, which use `Identifier` as the key. A registry is a tree: each node is a `RegistryKey`, which is itself a table keyed by `Identifier`.

## Identifier

An `Identifier` has the form `namespace:path`:

- `namespace` identifies the mod; only lower-case letters, digits, underscores, dots and dashes are allowed.
- `path` identifies the content inside the mod and must not be blank.

```java
Identifier id = Identifier.withNamespace("example-mod", "example_item");
Identifier fallback = Identifier.withDefaultNamespace("example_item");
```

`withDefaultNamespace` uses the default namespace `java-block-game-engine`. See [Identifier](../core/api/Identifier.md) for details.

## Core registry

The core module's root is `Registries.ROOT`, with identifier `java-block-game-engine:root`.

`Registries.child(String path)` creates and registers a child table under `ROOT` using the default namespace, and returns the table. Calling it again with the same path throws `IllegalStateException` because of the duplicate key. The core module currently has no predefined content tables such as `BLOCK` or `ITEM`; create them in a mod's initialization when needed:

```java
public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        RegistryKey<String> items = Registries.child("example_items");
        items.register(Identifier.withNamespace("example-mod", "example_item"), "example_item");
    }
}
```

`RegistryKey` provides:

- `register(Identifier, T)`: registers and returns the value; a duplicate key or a frozen table throws `IllegalStateException`.
- `register(Registrable<T>)`: registers using the object's own identifier.
- `get(Identifier)`: returns `null` when absent.
- `getOrDefault(Identifier, T)`: returns the fallback when absent.
- `contains(Identifier)`: whether the key exists.
- `size()`: number of entries.
- `entrySet()`: read-only view.
- `getIdentifier()`, `getParent()`: the current table's identifier and parent table.

`freeze()` and `isFrozen()` are deprecated; calling them is not required. See [RegistryKey](../core/api/RegistryKey.md) for details.

## Client registries

Client-only content uses the independent `ClientRegistries`, whose root is `jbge-client:root` and which is not under `Registries.ROOT`. The current predefined tables are:

| Constant | Type | Identifier |
| --- | --- | --- |
| `CONFIG_GROUP` | `RegistryKey<ConfigGroup>` | `jbge-client:config_group` |
| `PUBLISHER` | `RegistryKey<Publisher>` | `jbge-client:publisher` |
| `FUNCTION` | `RegistryKey<Function>` | `jbge-client:function` |
| `HOST` | `RegistryKey<Host>` | `jbge-client:host` |

It also provides `ClientRegistries.child(String path)` to create child tables in the client namespace. See [ClientRegistries](../client/api/ClientRegistries.md) for details.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
