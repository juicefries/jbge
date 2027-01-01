# Module Dependency

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleDependency.md)

The default loader `DesktopModLoader` reads `depends` from `mod.json`, validates version constraints, and then sorts mods by dependency order.

## Declaration

```json
{
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}",
    "example-lib": {
      "version": "1.2.0",
      "compatible_version": ["1.1.0", "1.3.0"]
    }
  }
}
```

- The `java` value is a Java version constraint string. It is not used for mod sorting and is not included in `ModInfo.dependencies`.
- Every other key is a mod ID; its value must be an object with a required `version` and an optional `compatible_version` array. Omitting `compatible_version` is equivalent to an empty array.
- The old `depends.libs` array is no longer read; the default loader treats it as an invalid dependency object and throws `ModLoadException`.
- When no other mod is required, `depends` may be omitted or empty.

## Java version constraint

`depends.java` can be, for example, `>=25`. The default loader gets the current Java feature version from `Runtime.version().feature()` and supports:

- `>=`, `<=`, `>`, `<`;
- `=` or `==` (a constraint without an operator also compares for equality).

Multiple conditions may be separated by whitespace or commas and must all match. An unsatisfied or malformed constraint throws `ModLoadException` with the mod ID in the message.

At build time `${java}` is replaced by the build JDK's major version; for example `">=25"` requires the runtime Java feature version to satisfy that constraint.

## The jbge dependency and compatible versions

`depends.jbge` describes the JBGE versions a mod is compatible with through `jbge.version` and `jbge.compatible_version`. The loader accepts the dependency when:

```text
current JBGE version == version
or current JBGE version ∈ compatible_version
or version ∈ the current JBGE compatible list (Version.getCompatibleVersion())
```

That is:

- an exact match with the version the mod was built against always passes;
- when a newer or older JBGE loads a mod built against another version, the mod can explicitly list the other version in `compatible_version`;
- a newer JBGE can also declare compatibility with older mod versions through `Version.getCompatibleVersion()`.

`version` and `compatible_version` are normally produced by build placeholders:

- `"version": "${version}"` becomes the project version, currently `0.0.5`;
- `"compatible_version": ["${compatibles}"]` has its placeholder element removed and replaced by the current compatible version list; existing elements are kept and deduplicated;
- the list comes from `jbgeCompatibleVersions` in the root build script. It is currently empty, so default builds produce `"compatible_version": []`.

For a Java field to receive the compatible version array, it must be declared `String[]` and annotated with `@BuildTimeFill(Fields.COMPATIBLES)`; the build leaves fields of other types unassigned. See [BuildTimeFill](../core/api/BuildTimeFill.md) and [Fields](../core/api/Fields.md).

## Other mod dependencies

`depends.<modId>` declares a dependency on another loaded mod. The loader checks whether:

- the dependency mod's actual version equals the declared `version`, or
- the dependency mod's actual version is listed in `compatible_version`.

Otherwise it throws `ModLoadException` with the mod ID, required version, compatible list and actual version.

## Sorting and error rules

- The core mod `jbge` must exist and is always first in load order.
- Every dependency key except `java` participates in sorting and missing-dependency checks.
- A missing dependency fails loading with `ModLoadException`; the message lists the missing dependencies.
- A dependency cycle fails loading with `ModLoadException`; the message lists the remaining mods.
- A duplicate mod ID also fails loading.

`ModInfo.dependencies` contains the manifest's mod dependency keys excluding `java`; the full dependency objects and compatible lists are available through the `ModLoader.ModManifest` returned by `ModLoader.getManifest(id)`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
