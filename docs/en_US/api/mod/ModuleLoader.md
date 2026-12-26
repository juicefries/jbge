# Module Loader

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleLoader.md)

The mod loader discovers mods, resolves the dependency order and executes entry points.

The loader is replaceable: a loader is described by `data/<loader id>/mod_loader.json`, and at most one loader is active at a time.

## Loader description

The file is at `data/<loader id>/mod_loader.json`, inside a loader jar or provided as a built-in class path resource.

```json
{
  "name": "DesktopModLoader",
  "version": "0.0.3",
  "entrance": "cn.jbge.client.launcher.DesktopModLoader"
}
```

| Field | Description |
| --- | --- |
| `name` | Display name of the loader. When blank, a jar falls back to its file name and a built-in loader falls back to the directory name. |
| `version` | Version, optional, defaults to an empty string. |
| `entrance` | Full name of the entry class, which must implement `cn.jbge.api.ModLoader`. |

The startup code currently reads only the three fields above, not `authors`, `description`, `licenses` and similar fields.

## Selection order

At startup, `DesktopClientBootstrap`:

1. Scans `.jar` files under `<home>/ModLoader/`, sorted by file name; skips file names listed in the `disabled` array of `<home>/ModLoader/loader.json`.
2. The first jar that contains a `data/<id>/mod_loader.json` with a readable descriptor is used; its entry class is loaded with a separate `URLClassLoader` (parent is the bootstrap's class loader).
3. If no usable jar exists, the built-in `DesktopModLoader` is used (found from `data/<id>/mod_loader.json` on the class path).

The entry class must implement `ModLoader` and provide a no-argument constructor. If no loader is found or mod loading fails, the desktop startup entry logs the error and terminates the process.

## ModLoader interface

```java
List<ModInfo> load(AssetsManager assets, Path home);
```

Reads resources through `assets`, with `home` as the runtime directory, and returns mods in load order; throws `RuntimeException` on failure. See [ModLoader](../core/api/ModLoader.md) for the interface.

## Default loader DesktopModLoader

`cn.jbge.client.launcher.DesktopModLoader` is the built-in desktop client loader.

- `new DesktopModLoader()`: `clientSide = true`, runs both `main` and `client` phases.
- `new DesktopModLoader(boolean clientSide)`: specifies whether the `client` phase runs.
- `CORE_MOD_ID` = `"java-block-game-engine"`, `MAIN_ENTRYPOINT` = `"main"`, `CLIENT_ENTRYPOINT` = `"client"`.

Behavior of `load(AssetsManager, Path)`:

1. `assets` must be a `DesktopAssetsManager`, otherwise `ModLoadException` is thrown.
2. Scans built-in mods: finds and reads each `data/<directory>/mod.json` through `assets.list("data")`.
3. Scans external mods: reads `*.jar` files under `<home>/mods/`, sorted by file name; takes the first `data/<directory>/mod.json` in each jar after path sorting (a warning is logged when there are several). A `URLClassLoader` is created for each jar (parent is `DesktopModLoader`'s class loader) and registered in `assets`.
4. The mod ID comes from `id` in the JSON; missing or duplicate IDs are rejected.
5. Sorts by `depends.libs[].id`: the core mod `java-block-game-engine` must exist and is always first; the rest follow dependency order. A missing dependency or cycle throws `ModLoadException`. `ModInfo.order` is written from 0 in the resulting order.
6. Runs all mods' `main` entry points (`ModInitializer`) first, then all `client` entry points (`ClientModInitializer`) when `clientSide` is `true`. Within a phase, mods run in mod order and entry points in array order. Entry classes are loaded with their jar's class loader (built-in mods use `DesktopModLoader`'s class loader).
7. Mods without entry points are not initialized; mods declaring only `client` entry points are not initialized when `clientSide = false`.
8. Returns `List<ModInfo>`; each `initialized` flag says whether an entry point was executed successfully.

Loading failures throw `ModLoadException` (a subclass of `RuntimeException`).

## index.json

After successful loading, the desktop host writes `<home>/mods/index.json` (only rewritten when the content changed), recording the active loader and every discovered mod:

```json
{
  "schemaVersion": 1,
  "loader": {
    "name": "DesktopModLoader",
    "version": "0.0.3",
    "source": "builtin",
    "entrance": "cn.jbge.client.launcher.DesktopModLoader"
  },
  "mods": [
    {
      "id": "java-block-game-engine",
      "version": "0.0.3",
      "entrypoints": {
        "main": ["cn.jbge.JavaBlockGameEngine"]
      },
      "source": "builtin",
      "dependencies": [],
      "order": 0,
      "initialized": true
    }
  ]
}
```

- `loader.source`: `builtin` for the built-in loader, `ModLoader/<file name>` for an external loader.
- `mods[].source`: `builtin` for built-in mods, `mods/<file name>` for external mods.
- `mods[].entrypoints`: only entry point kinds that were actually declared and are non-empty.
- `mods[].dependencies`: list of required mod IDs.

`ModIndex` and `LoaderInfo` are the data classes for index.json; see [ModInfo](../core/api/ModInfo.md) for its fields.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
