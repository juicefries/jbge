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

Keys of `entrypoints` are entry point kinds (such as `main` and `client`); values are lists of entry class names. `dependencies` holds the IDs of required mods. `source` is an origin marker such as `builtin` or `mods/xxx.jar`.

`toString()` returns `id@version`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
