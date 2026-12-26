# Module Entrypoints

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleEntrypoints.md)

Entry points describe where a mod starts executing at runtime.

There are two kinds of entry points:

- `main`: the main entry point, executed on both the server and the client.
- `client`: the client entry point, executed on the client only.

A mod may declare only one of them, or both.

## Declaration

Fill them in `entrypoints` of `mod.json`:

- A single entry point may be written as a string or as an array of strings.
- Array entries execute in order.
- Duplicate class names within the same entry point kind are deduplicated; `main` and `client` are not deduplicated against each other.

```json
{
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"]
  }
}
```

A `main` entry class must implement `cn.jbge.api.ModInitializer`; a `client` entry class must implement `cn.jbge.api.ClientModInitializer`. Entry classes must also be ordinary `public`, non-abstract classes with a public no-argument constructor.

## Timing

The default loader first sorts mods by dependencies, then initializes in phases:

1. `main` phase: every mod's `main` entry points execute in load order.
2. `client` phase: after the `main` phase finishes, a client loader executes every mod's `client` entry points in load order.

`DesktopModLoader(false)` runs only the `main` phase and does not execute `client` entry points.

## Mods without entry points or with client-only entry points

A mod that declares no entry point is still discovered and sorted, and the desktop host writes it into `mods/index.json`, but it is not initialized. The log reports `discovered but not initialized`.

A mod that declares only `client` entry points is not initialized on a non-client loader.

## Class loading

Entry classes are loaded through `Class.forName` only when their phase actually runs, never during discovery. Therefore, as long as a host does not run the `client` phase, client classes referenced by client entry points are not loaded on that host.

If an entry class cannot be found, does not implement the required interface, cannot be instantiated, or throws `RuntimeException` from `onInitialize()`, loading fails with `ModLoadException`; the error message includes the relevant parts of the mod ID, entry point kind and class name.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
