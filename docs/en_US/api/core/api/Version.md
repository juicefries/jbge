# Version

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Version.md)

`cn.jbge.api.Version`

The read-only entry point for JBGE version information. It implements `Uninitialized` and cannot be instantiated.

## Fields

| Field | Type | Description |
| --- | --- | --- |
| `public final static String VERSION` | `String` | JBGE version of the current build, filled by `@BuildTimeFill(Fields.VERSION)` at build time; currently `"0.0.5"`. |

## Methods

```java
public static String[] getCompatibleVersion();
```

Returns the additional compatible JBGE versions declared by this build. The return value is a copy of the internal array; modifying it does not affect later calls. The list comes from the build-filled `compatibles` field and is empty in the current default build.

## Build-time filling

```java
@BuildTimeFill(Fields.VERSION)
public final static String VERSION = "";

@BuildTimeFill(Fields.COMPATIBLES)
private final static String[] compatibles = {};
```

- `VERSION` receives the project version from the root build script.
- `compatibles` receives `jbgeCompatibleVersions` from the root build script, the same list used to replace `${compatibles}` in mod manifests.
- Both are filled at build time through [BuildTimeFill](BuildTimeFill.md); see [Fields](Fields.md).

## Version compatibility use

When the default loader checks `depends.jbge`, it combines `VERSION` and `getCompatibleVersion()`: the dependency is compatible when the mod's declared `version` equals the current JBGE version, or the current version appears in the mod's `compatible_version`, or the declared version appears in this class's compatible list. See [Module Dependency](../../mod/ModuleDependency.md) for the exact rules.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
