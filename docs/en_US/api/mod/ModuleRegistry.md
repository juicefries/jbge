# Module Registry

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleRegistry.md)

## Introduction

Mod content (blocks, items, entities and so on) is registered into registries.
A registry uses an `Identifier` as its key.

The registries also form a tree: the root registry `Registries.ROOT` holds one
registry per content kind.

## Identifier

An `Identifier` has the form `namespace:path`:

* `namespace` identifies the mod; only lower-case letters, digits, underscores,
  dots and dashes are allowed.
* `path` identifies the content inside that mod and must not be empty.

```java
Identifier id = Identifier.withNamespace(MOD_ID, "example_block");
Identifier fallback = Identifier.withDefaultNamespace("example_block");
```

`withDefaultNamespace` uses the engine default namespace `java-block-game-engine`.

## Registering content

Get a registry through `Registries.child` in the main entry point, then `register`:

Note: `Block` is still a stub; the example below will only compile and run once the block system exists.

```java
public final class ExampleMod implements ModInitializer {

    public final static String MOD_ID = "example-mod";

    @Override
    public void onInitialize() {
        Identifier id = Identifier.withNamespace(MOD_ID, "example_block");
        Block block = new Block(id);
        Registries.BLOCK.register(id, block);
    }

}
```

`RegistryKey` provides:

* `register(Identifier, T)` Register; a duplicate key throws.
* `get(Identifier)` Returns `null` when absent.
* `getOrDefault(Identifier, T)` Returns the fallback when absent.
* `contains(Identifier)` Whether the key exists.
* `size()` Number of entries.
* `entrySet()` Read-only view.

`freeze()` is still reserved and is not required to be called yet.

## Client registries

Client-only content uses `ClientRegistries`, an independent root that does not
interfere with the server registries:

* The root is `jbge-client:root`.
* `COMPONENT_TYPE` The component type registry.
* `CLIENT_GAME_EVENT` The client game event registry.

A server process never loads client mods, so `ClientRegistries` does not exist
on the server. Walking `Registries.ROOT` never reaches the client registries.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-12
