# Registries

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registries.md)

`cn.jbge.api.Registries`

The registry root of the core module.

## Root

`Registries.ROOT`: `RegistryKey<RegistryKey<?>>`, identifier `java-block-game-engine:root`.

## Child tables

`Registries.child(String path)` creates and registers a child table under `ROOT`, using the default namespace, and returns the table.

- A `null` `path` throws `NullPointerException`.
- Calling it again with the same path throws `IllegalStateException` (duplicate key) when registering into `ROOT`.

The core module currently has no predefined content tables such as `BLOCK` or `ITEM`; create them in a mod's initialization when needed:

```java
RegistryKey<String> table = Registries.child("example_items");
table.register(Identifier.withNamespace("example-mod", "rusty_sword"), "rusty_sword");
```

Client-only registries use the independent [ClientRegistries](../../client/api/ClientRegistries.md) and are not under `Registries.ROOT`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
