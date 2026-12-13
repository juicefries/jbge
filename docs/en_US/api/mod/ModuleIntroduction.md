# Module Introduction

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleIntroduction.md)

## Introduction

This section describes the mod API of `JBGE` itself.

During actual operation, the native content of `JBGE` itself also counts as a mod,
because I found that quite interesting, so I simply made it in mod form.

Starting with 0.0.2, mods are split by entry point: a mod that declares a `main`
entry point is initialized on both the server and the client, and a mod that
declares a `client` entry point is initialized on the client only.
A mod may declare both.

## Entry example

A basic example so the program can find and load the mod at runtime.

If you need icon display, place one `icon.png` in `assets/you_mod/`.

### Java side

Implement the interface so the program can reflectively load it.

The implementation class name is not restricted, but it is usually recommended to use the full mod name.

The class must satisfy the following requirements at load time:

* Not abstract
* Not an interface
* Must have a no-argument constructor
* Visibility must be `public`
* Normally accessible under `JPMS`

Writing a plain class directly is recommended.

The main entry point implements `ModInitializer`:

```java
package org.example;

import cn.jbge.api.ModInitializer;

public final class ExampleMod implements ModInitializer {

    // The mod ID, just keep it as a constant.
    public final static String MOD_ID = "example-mod";

    public ExampleMod() {

    }

    @Override
    public void onInitialize() {
        // The mod entry, initialization method
    }

}
```

The client entry point implements `ClientModInitializer`, and is only called on the client:

```java
package org.example;

import cn.jbge.api.ClientModInitializer;

public final class ExampleClientMod implements ClientModInitializer {

    public ExampleClientMod() {

    }

    @Override
    public void onInitialize() {
        // The client entry, initialization method
    }

}
```

### JSON side

Used so the program can find and load the mod; basically the entry class location is specified here.

The file must be placed at `data/you_mod/` and the name is fixed as `mod.json`.

Parameters:

* `schemaVersion` Schema version.
* `id` Mod ID, must match the runtime one, used for ownership.
* `writtenName` Written name, basically the mod title in config.
* `abbreviation` Abbreviation.
* `version` Version.
* `description` Description, at least one line. Newlines add a raw line; `\n` can also be used to avoid writing very long content.
* `authors` Authors, multiple allowed.
* `contact` Contact: `homepage` for the homepage, `sources` for source code.
* `licenses` Licenses, multiple licenses may be specified.
* `license` License. When only one is specified it covers all parts of the mod by default. For example `license-assets` is the asset license, and so on.
* `entrypoints` Entry points; `main` points to the main initializer, `client` points to the client initializer. Both accept a string or an array of strings.
* `depends` Dependencies; `jbge` and `java` are reserved keys for the engine version and the `JDK` version (`~all` means all versions are supported), not a dependency on a mod (the engine mod id is `java-block-game-engine`); mod dependencies live in `libs`, see [Module Dependency](/docs/en_US/api/mod/0.0.2/ModuleDependency.md).

```json
{
  "schemaVersion" : 1,
  "id" : "example-mod",
  "writtenName" : "ExampleMod",
  "abbreviation" : ["example","Example"],
  "version" : "0.0.2",
  "description": ["This is a line of description."],
  "authors" : ["you"],
  "contact": {
    "homepage": "https://example.org/",
    "sources": "https://example.org/"
  },
  "licenses" : {
    "license" : "MIT"
  },
  "entrypoints" : {
    "main" : "org.example.ExampleMod",
    "client" : ["org.example.ExampleClientMod"]
  },
  "depends" : {
    "jbge" : "~all",
    "java": ">=25"
  }
}
```

For the timing and rules of entry points, see [Module Entrypoints](/docs/en_US/api/mod/0.0.2/ModuleEntrypoints.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-12
