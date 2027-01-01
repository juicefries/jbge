# ModInfo

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ModInfo.md)

`cn.jbge.api.ModInfo`

Information about a loaded mod; also an element of the `mods` array in `mods/index.json`. A plain data class.

## Constructors

- `new ModInfo()`: default values.
- `new ModInfo(String id, String version, String source)`: sets `id`, `version` and `source`.

## Fields and accessors

| Field | Default | Accessors |
| --- | --- | --- |
| `String id` | `null` | `getId()` / `setId(String)` |
| `String version` | `null` | `getVersion()` / `setVersion(String)` |
| `Map<String, List<String>> entrypoints` | empty `LinkedHashMap` | `getEntrypoints()` / `setEntrypoints(Map)` (`null` resets to empty) |
| `String source` | `null` | `getSource()` / `setSource(String)` |
| `List<String> dependencies` | empty `ArrayList` | `getDependencies()` / `setDependencies(List)` (`null` resets to empty) |
| `int order` | `0` | `getOrder()` / `setOrder(int)` |
| `boolean initialized` | `false` | `isInitialized()` / `setInitialized(boolean)` |

Keys of `entrypoints` are entry point kinds (`main`, `client`, `server`); values are lists of entry class names. The default loader adds a key only for a kind that is actually declared and non-empty in the manifest. `dependencies` holds the required mod IDs, i.e. the keys of `depends` except `java`; version constraints and the full manifest are not stored here and are read as a `ModManifest` through `ModLoader.getManifest(id)` or `ModLoader.getManifests()`. `source` is an origin marker such as `builtin` or `mods/xxx.jar`.

`order` is the load order (starting at 0, with the core mod `jbge` first); `initialized` says whether the mod finished initialization on this host. The default loader writes these values after initialization and the host uses them to generate `mods/index.json`.

`toString()` returns `id@version`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
