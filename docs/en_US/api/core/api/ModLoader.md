# ModLoader

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ModLoader.md)

`cn.jbge.api.ModLoader`

The mod loader interface, splitting loading into discovery, validation and initialization.

## Entry point constants

| Constant | Value | Description |
| --- | --- | --- |
| `ENTRYPOINT_MAIN` | `"main"` | Runs on every host environment. |
| `ENTRYPOINT_CLIENT` | `"client"` | Runs only on a client host. |
| `ENTRYPOINT_SERVER` | `"server"` | Runs only on a server host. |

## Loading methods

```java
List<ModInfo> discover(AssetsManager assets, Path home);
void initialize(List<ModInfo> mods);
default List<ModInfo> load(AssetsManager assets, Path home);
```

- `discover`: scans and validates manifests, filters by environment, checks Java and dependency compatibility, and resolves dependency order; no entry point runs.
- `initialize`: initializes the mods returned by `discover`; runs all `main` entry points first, then `client` or `server` entry points according to the host environment.
- `load`: the default implementation calls `discover` then `initialize` and returns mods in load order.

Failures are reported as `RuntimeException` (the default implementation uses `ModLoadException`).

## Environment and manifests

```java
default EnvironmentType getEnvironmentType();
default boolean isClient();
default boolean isServer();
default Map<String, ModManifest> getManifests();
default ModManifest getManifest(String modId);
```

- `getEnvironmentType()` defaults to `EnvironmentType.Client`; the default loader returns `Client` or `Server` according to its constructor.
- `isClient()` / `isServer()` check for `EnvironmentType.Client` / `EnvironmentType.Server`.
- `getManifests()` returns the manifests from the latest discovery keyed by mod ID; `getManifest(id)` returns one manifest or `null` when absent. The interface defaults to an empty map.
- Default implementations do not parse manifests; providing full manifests is a concrete loader's responsibility.

## Nested types

```java
record ModDependency(String version, List<String> compatibleVersions) {}
```

`ModDependency` describes a versioned dependency from a manifest: `version` is the version it was built against and `compatibleVersions` is the list of additional compatible versions. The constructor normalizes `null`: the version becomes an empty string and the compatible list becomes empty.

```java
record ModManifest(
    int schemaVersion,
    String id,
    String writtenName,
    List<String> abbreviation,
    String version,
    List<String> description,
    List<String> authors,
    Map<String, String> contact,
    Map<String, String> licenses,
    EnvironmentType environment,
    Map<String, List<String>> entrypoints,
    Map<String, ModDependency> dependencies,
    String javaConstraint
) {}
```

`ModManifest` is the validated full manifest:

- null lists, maps and `environment` normalize to empty collections or `EnvironmentType.All`;
- `dependencies` excludes the `java` constraint, which is stored separately in `javaConstraint` (`null` when absent);
- keys of `entrypoints` are entry point kinds (`main`, `client`, `server`) and values are entry class name lists;
- it is an immutable data view; full manifests are read through these methods instead of being put into `ModInfo`.

See [Module Loader](../../mod/ModuleLoader.md) for the default desktop loader and loading rules.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
