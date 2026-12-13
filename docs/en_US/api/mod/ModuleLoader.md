# Module Loader

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleLoader.md)

## Introduction

The mod loader discovers mods, resolves the dependency order and executes entry points.

The loader itself is replaceable: a loader is described by
`data/<loader id>/mod_loader.json`, and at most one loader is active at a time.

## Loader description

The file is placed at `data/you_loader/mod_loader.json` inside the loader jar.

```json
{
  "name" : "DesktopModLoader",
  "authors" : ["juicefries"],
  "version" : "0.0.2",
  "description" : "JBGE's default desktop mod loader.",
  "licenses" : {
    "license" : "MIT"
  },
  "entrance" : "cn.jbge.client.DesktopModLoader"
}
```

Parameters:

* `name` The loader name.
* `version` The loader version.
* `description` Description.
* `authors` Authors.
* `licenses` Licenses.
* `entrance` The entry class implementing `cn.jbge.api.ModLoader`.

## Replacing the loader

On startup the loader is chosen in this order:

1. Scan the jars under `<home>/ModLoader/`, sorted by file name; the first one that
   contains `mod_loader.json` is used.
2. If a jar is listed in the `disabled` array of `<home>/ModLoader/loader.json`, it is skipped.
3. If no usable jar is found, the built-in `DesktopModLoader` is used.

## ModLoader interface

```java
List<ModInfo> load(AssetsManager assets, Path home);
```

The loader reads resources through `AssetsManager` and returns the mods in load order.

## Default loader

The behaviour of `DesktopModLoader`:

* Scans the built-in `data/*/mod.json`.
* Scans `data/*/mod.json` inside `<home>/mods/*.jar`.
* Sorts by `depends.libs[].id`, with the core mod `java-block-game-engine` always first.
* Executes the `main` entry points first, then the `client` entry points (client only).
* Hands the result to the host, which (`DesktopClientBootstrap`) writes it into `<home>/mods/index.json`.

The constructor parameter `clientSide` of `DesktopModLoader` tells whether the
host is a client; it defaults to `true`.

## index.json

```json
{
  "schemaVersion" : 1,
  "loader" : {
    "name" : "DesktopModLoader",
    "version" : "0.0.2",
    "source" : "builtin",
    "entrance" : "cn.jbge.client.DesktopModLoader"
  },
  "mods" : [
    {
      "id" : "java-block-game-engine",
      "version" : "0.0.2",
      "entrypoints" : {
        "main" : ["cn.jbge.JavaBlockGameEngine"]
      },
      "source" : "builtin",
      "dependencies" : [],
      "order" : 0,
      "initialized" : true
    }
  ]
}
```

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-12
