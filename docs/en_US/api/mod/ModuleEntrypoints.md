# Module Entrypoints

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleEntrypoints.md)

Entry points describe where a mod starts executing at runtime.

There are three kinds of entry points:

- `main`: the main entry point, executed on both client and server hosts.
- `client`: the client entry point, executed only on a client host.
- `server`: the server entry point, executed only on a server host.

A mod may declare only one of them, or several.

## Environment and entry points

The manifest's `environment` field determines whether the mod is discovered and loaded:

- `*` (`EnvironmentType.All`): loadable on both client and server hosts.
- `client` (`EnvironmentType.Client`): loaded only on a client host; the server does not discover it.
- `server` (`EnvironmentType.Server`): loaded only on a server host; the client does not discover it.

After environment filtering, a host runs only the phases it can run: a client host runs `main`, then `client`; a server host runs `main`, then `server`. `EnvironmentType.of` also accepts the aliases declared by the enum (such as `all`, `Client` and `SERVER`).

## Declaration

Fill them in `entrypoints` of `mod.json`:

- A single entry point may be written as a string or as an array of strings.
- Array entries execute in order.
- Duplicate class names within the same entry point kind are deduplicated; different kinds are not deduplicated against each other.
- The default loader reads the `main`, `client` and `server` kinds.

```json
{
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"],
    "server": ["org.example.ExampleServerMod"]
  }
}
```

- A `main` entry class must implement `cn.jbge.api.ModInitializer`.
- A `client` entry class must implement `cn.jbge.api.ClientModInitializer`.
- A `server` entry class must implement `cn.jbge.api.ServerModInitializer`.

Entry classes must also be ordinary `public`, non-abstract classes with a public no-argument constructor.

## Timing

The default loader first sorts mods by dependencies, then initializes in phases:

1. `main` phase: every mod's `main` entry points execute in load order.
2. A client host runs the `client` phase; a server host runs the `server` phase.

Therefore:

- `new DesktopModLoader()` uses `EnvironmentType.Client` and runs `main` and `client`.
- `new DesktopModLoader(false)` or `new DesktopModLoader(EnvironmentType.Server)` uses `EnvironmentType.Server` and runs `main` and `server`.

## Mods without a usable entry point

A mod that declares no entry point is still discovered and sorted, and the desktop host writes it into `mods/index.json`, but it is not initialized. The log reports `has no entry point, discovered but not initialized`.

A mod that declares only `client` entry points while its `environment` is `*` is still discovered on a server host, but has no runnable entry point there and is not initialized; a hint is logged. A mod whose `environment` is `client` is filtered out during discovery on a server.

## Class loading

Entry classes are loaded through `Class.forName` only when their phase actually runs, never during discovery. Therefore, as long as a host does not run the `client` phase, client classes referenced by client entry points are not loaded on that host.

If an entry class cannot be found, does not implement the required interface, cannot be instantiated, or throws `RuntimeException` from `onInitialize()`, loading fails with `ModLoadException`; the error message includes the relevant parts of the mod ID, entry point kind and class name.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
