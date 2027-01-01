# Module Loader

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleLoader.md)

The mod loader discovers mods, reads and validates their manifests, filters by host environment, checks dependency compatibility, resolves the dependency order and executes entry points.

The loader is replaceable: a loader is described by `data/<loader id>/mod_loader.json`, and at most one loader is active at a time.

## Loader description

The file is at `data/<loader id>/mod_loader.json`, inside a loader jar or provided as a built-in class path resource.

```json
{
  "name": "JBGE Default Mod Loader",
  "version": "${version}",
  "entrance": "cn.jbge.client.launcher.DesktopModLoader"
}
```

| Field | Description |
| --- | --- |
| `name` | Display name of the loader. When blank, a jar falls back to its file name and a built-in loader falls back to the directory name. |
| `version` | Version, optional, defaults to an empty string; build placeholders such as `${version}` are supported. |
| `entrance` | Full name of the entry class, which must implement `cn.jbge.api.ModLoader`. |

The file may also contain descriptive fields such as `authors`, `description` and `licenses`; `DesktopClientBootstrap` currently reads only `name`, `version` and `entrance`. The built-in default loader is displayed as `JBGE Default Mod Loader` at version `0.0.5`.

## Selection order

At startup, `DesktopClientBootstrap`:

1. Scans `.jar` files under `<home>/ModLoader/`, sorted by file name; skips file names listed in the `disabled` array of `<home>/ModLoader/loader.json`.
2. The first jar that contains a `data/<id>/mod_loader.json` with a readable descriptor is used; its entry class is loaded with a separate `URLClassLoader` (parent is the bootstrap's class loader).
3. If no usable jar exists, the built-in `DesktopModLoader` is used (found from `data/<id>/mod_loader.json` on the class path).

The entry class must implement `ModLoader` and provide a no-argument constructor. If no loader is found or mod loading fails, the desktop startup entry logs the error and terminates the process.

## The ModLoader interface

`cn.jbge.api.ModLoader` splits loading into discovery and initialization, with a default combined entry point:

```java
List<ModInfo> discover(AssetsManager assets, Path home);
void initialize(List<ModInfo> mods);
default List<ModInfo> load(AssetsManager assets, Path home);
```

- `discover`: scans manifests, validates fields, filters environment, checks Java and dependency compatibility, and resolves ordering; it executes no entry point.
- `initialize`: uses the mods returned by `discover`, runs `main` first and then `client` on a client host or `server` on a server host.
- `load`: the default implementation calls `discover` then `initialize` and returns `List<ModInfo>`.

Other methods:

- `getEnvironmentType()`: returns the host `EnvironmentType`; defaults to `EnvironmentType.Client`.
- `isClient()` / `isServer()`: host checks.
- `getManifests()` / `getManifest(String modId)`: full `ModManifest` values from the latest discovery.
- Nested records `ModManifest` and `ModDependency`: full manifest metadata and dependency version/compatible lists.
- Entry point constants: `ENTRYPOINT_MAIN`, `ENTRYPOINT_CLIENT`, `ENTRYPOINT_SERVER`.

See [ModLoader](../core/api/ModLoader.md) for the full interface.

## Default loader DesktopModLoader

`cn.jbge.client.launcher.DesktopModLoader` is the built-in default loader of the desktop client. It can also run in the server environment, providing a common loading path for the future server implementation.

- `new DesktopModLoader()`: uses `EnvironmentType.Client`.
- `new DesktopModLoader(boolean clientSide)`: `true` maps to `Client`, `false` to `Server`.
- `new DesktopModLoader(EnvironmentType environment)`: accepts `Client` or `Server`; `All` throws `IllegalArgumentException`, `null` throws `NullPointerException`.
- `new DesktopModLoader(String environment)`: resolves through `EnvironmentType.of(String)`, so the enum aliases are accepted.
- Constants: `CORE_MOD_ID = "jbge"`, `MAIN_ENTRYPOINT = "main"`, `CLIENT_ENTRYPOINT = "client"`, `SERVER_ENTRYPOINT = "server"`.

### Behavior of discover

1. `assets` must be a `DesktopAssetsManager`, otherwise `ModLoadException` is thrown.
2. Built-in mods: finds and reads each `data/<directory>/mod.json` through `assets.list("data")`.
3. External mods: reads `*.jar` files under `<home>/mods/`, sorted by file name; takes the first `data/<directory>/mod.json` in each jar after path sorting (a warning is logged when there are several). A `URLClassLoader` is created for each jar (parent is `DesktopModLoader`'s class loader); only mods passing the environment filter register it in `assets`.
4. Reads and validates the manifest: `schemaVersion` must be `1`; `id` and `version` are required; wrongly typed fields throw `ModLoadException`; duplicate IDs are rejected.
5. Environment filter: only mods whose `environment` is `All`/`*` or equals the host environment (`Client` or `Server`) are included; others are skipped.
6. Validates `depends.java` and mod version compatibility, then sorts by dependencies. The core mod `jbge` must exist under the current host environment and is always first; other mods follow dependency order. Missing dependencies, incompatible versions, cycles or a missing core mod throw `ModLoadException`.
7. Writes `ModInfo.order` (starting at 0), entry points and dependency IDs; full manifests are stored for `ModLoader.getManifest(s)`.
8. Returns the mods in load order. No entry point has run yet.

### Behavior of initialize

1. Takes the `discover` result and finds the matching `ModRecord` for each mod; a mod that was not in the most recent discovery throws `ModLoadException`.
2. Writes `order` again from the passed order.
3. Runs every `main` entry point (`ModInitializer`); then a client host runs every `client` entry point (`ClientModInitializer`) and a server host runs every `server` entry point (`ServerModInitializer`).
4. Entry classes are loaded only when their phase runs: external mods use their jar's `URLClassLoader`, built-in mods use `DesktopModLoader`'s class loader; within a phase, mods run in order and entry points in array order.
5. Mods without entry points are not initialized; mods without a runnable entry point on this host get a hint log; missing classes, wrong interfaces, instantiation failures and `RuntimeException` from `onInitialize()` all become `ModLoadException`.

`load(AssetsManager, Path)` runs `discover` and then `initialize`; loading failures are reported as `ModLoadException` (a subclass of `RuntimeException`).

## index.json

After successful loading, the desktop host writes `<home>/mods/index.json` (only rewritten when the content changed), recording the active loader and every discovered mod. Example (0.0.5, client environment):

```json
{
  "schemaVersion": 1,
  "loader": {
    "name": "JBGE Default Mod Loader",
    "version": "0.0.5",
    "source": "builtin",
    "entrance": "cn.jbge.client.launcher.DesktopModLoader"
  },
  "mods": [
    {
      "id": "jbge",
      "version": "0.0.5",
      "entrypoints": {
        "main": ["cn.jbge.JavaBlockGameEngine"]
      },
      "source": "builtin",
      "dependencies": ["jbge"],
      "order": 0,
      "initialized": true
    }
  ]
}
```

- `loader.source`: `builtin` for the built-in loader, `ModLoader/<file name>` for an external loader.
- `mods[].source`: `builtin` for built-in mods, `mods/<file name>` for external mods.
- `mods[].entrypoints`: only actually declared, non-empty entry point kinds.
- `mods[].dependencies`: dependency keys from `depends` excluding `java` (so the core mod also lists `jbge`).
- The client environment includes only mods passing the environment filter, so the built-in `jbge-server` does not appear in the client `index.json`; the server environment is the opposite.

`ModIndex` and `LoaderInfo` are the data classes for index.json; see [ModInfo](../core/api/ModInfo.md) for its fields. Full manifest metadata (`writtenName`, `description`, `authors`, `contact`, `licenses`, `environment` and dependency ranges) is not in `ModInfo`; read it through `ModLoader.getManifest(id)` / `getManifests()`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
