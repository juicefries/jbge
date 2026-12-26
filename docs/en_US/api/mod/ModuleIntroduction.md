# Module Introduction

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleIntroduction.md)

This section describes the 0.0.3 mod API. `JBGE` itself also provides content as a mod.

Starting with 0.0.2, mods are split by entry points: a mod that declares a `main` entry point is initialized on both the server and the client, and a mod that declares a `client` entry point is initialized on the client only. A mod may declare both.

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

### JSON side

The mod descriptor file is `data/<directory>/mod.json`. Built-in mods are scanned and read by the loader through `AssetsManager`; external mods go in `<home>/mods/*.jar`, and the loader scans `data/<directory>/mod.json` inside the jar. `id` comes from the JSON, not from the directory name.

Fields currently read by the default loader:

- `id`: the mod ID, required; a duplicate causes loading to fail.
- `version`: version string, optional, defaults to an empty string.
- `entrypoints`: entry points; `main` and `client` may each be a string or an array of strings.
- `depends.libs[].id`: list of required mod IDs.

Descriptive fields such as `writtenName`, `authors` and `licenses` are currently not read by the default loader.

```json
{
  "id": "example-mod",
  "version": "0.0.3",
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"]
  },
  "depends": {
    "libs": []
  }
}
```

For entry point rules, see [Module Entrypoints](ModuleEntrypoints.md); for dependencies, see [Module Dependency](ModuleDependency.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
