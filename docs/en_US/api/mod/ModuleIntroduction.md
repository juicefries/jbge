# Module Introduction

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleIntroduction.md)

This section describes the 0.0.5 mod API. `JBGE` itself also provides content as mods: `jbge`, `jbge-client` and `jbge-server` are all mods. The core mod `jbge` provides engine content through its `main` entry point.

Mods are split by entry point kinds: `main` runs on both client and server hosts; `client` runs only on a client host; `server` runs only on a server host. A mod may declare several kinds. The manifest's `environment` field also determines whether the mod belongs to the current host environment before it is loaded.

## Entry example

Used so the loader can find and load the mod.

### Java side

The entry class implements the corresponding interface for reflective loading by the loader.

- Not abstract, not an interface.
- Provides a public no-argument constructor.
- Visibility is `public`.
- Normally accessible under JPMS.

The main entry point implements `ModInitializer`:

```java
package org.example;

import cn.jbge.api.ModInitializer;

public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        // The mod initialization entry
    }
}
```

The client entry point implements `ClientModInitializer` and runs only on the client:

```java
package org.example;

import cn.jbge.api.ClientModInitializer;

public final class ExampleClientMod implements ClientModInitializer {

    @Override
    public void onInitialize() {
        // The client initialization entry
    }
}
```

The server entry point implements `ServerModInitializer` and runs only on the server:

```java
package org.example;

import cn.jbge.api.ServerModInitializer;

public final class ExampleServerMod implements ServerModInitializer {

    @Override
    public void onInitialize() {
        // The server initialization entry
    }
}
```

### JSON side

The mod descriptor file is `data/<directory>/mod.json`. Built-in mods are scanned and read by the loader through `AssetsManager`; external mods go in `<home>/mods/*.jar`, and the loader scans `data/<directory>/mod.json` inside the jar. `id` comes from the JSON, not from the directory name.

#### Manifest fields

The 0.0.5 default loader reads and validates these fields:

| Field | Required | Description |
| --- | --- | --- |
| `schemaVersion` | Yes | Manifest format version, currently must be `1`. |
| `id` | Yes | The mod ID; duplicates cause loading to fail. |
| `writtenName` | No | Display name; defaults to `id`. |
| `abbreviation` | No | Aliases, a string or an array of strings. |
| `version` | Yes | The mod version string. |
| `description` | No | Description text or an array of description lines. |
| `authors` | No | Authors, a string or an array of strings. |
| `contact` | No | Contact information object whose values must be strings. |
| `licenses` | No | License information object whose values must be strings. |
| `environment` | No | Load environment: `*`, `client` or `server`, default `*`; parsed by `EnvironmentType.of`. |
| `entrypoints` | No | Entry point object with `main`, `client` and/or `server`; each is a string or an array of strings. |
| `depends` | No | Dependency declaration object, described in [Module Dependency](ModuleDependency.md). |

The loader retains the full manifest as `ModLoader.ModManifest`, available through `ModLoader.getManifests()` and `getManifest(id)`. `ModInfo` remains the compact index entry written to `mods/index.json`.

A mod dependency in `depends` uses an object:

```json
{
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}"
  }
}
```

`depends.libs` is the old manifest field and is no longer read by the 0.0.5 default loader; it is rejected as an invalid dependency object.

#### Full example and build-time filling

```json
{
  "schemaVersion": 1,
  "id": "example-mod",
  "writtenName": "Example Mod",
  "abbreviation": ["example"],
  "version": "${version}",
  "description": ["An example mod."],
  "authors": ["Example Author"],
  "contact": {
    "homepage": "https://example.org/"
  },
  "licenses": {
    "license": "MIT"
  },
  "environment": "*",
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"],
    "server": ["org.example.ExampleServerMod"]
  },
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}"
  }
}
```

`mod.json` and `mod_loader.json` replace these placeholders during the build:

- `${version}` → the project version (currently `0.0.5`).
- `${java}` → the build JDK's major version (currently `25`).
- `${mod_id}` → the current module's mod ID.
- `${compatibles}` → the current JBGE compatible version list. When used as a JSON array element, that element is removed and replaced by the list's versions; existing elements are kept and duplicates are removed.

The compatible version list is maintained by `jbgeCompatibleVersions` in the root build script. The same list is also placed into `Version.compatibles` through `@BuildTimeFill`. See [Fields](../core/api/Fields.md) and [BuildTimeFill](../core/api/BuildTimeFill.md) for the placeholder constants and Java field filling rules.

For entry point rules, see [Module Entrypoints](ModuleEntrypoints.md); for dependency and compatibility rules, see [Module Dependency](ModuleDependency.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
