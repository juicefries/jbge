# Module Introduction

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/0.0.1/ModuleIntroduction.md)

## Introduction

This section describes the mod API of `JBGE` itself.

During actual operation, the native content of `JBGE` itself also counts as a mod,
because I found that quite interesting, so I simply made it in mod form.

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
* `entrypoints` Entry points; `main` points to the main mod initializer.
* `depends` Dependencies; `jbge` and `java` are reserved keys for the engine version and the `JDK` version (`~all` means all versions are supported), and are not a dependency on a mod named `jbge`; mod dependencies live in `libs`, see [Module Dependency](/docs/en_US/api/mod/0.0.1/ModuleDependency.md).

```json
{
  "schemaVersion" : 1,
  "id" : "example-mod",
  "writtenName" : "ExampleMod",
  "abbreviation" : ["example","Example"],
  "version" : "0.0.1",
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
    "main" : "org.example.ExampleMod"
  },
  "depends" : {
    "jbge" : "~0.0.1",
    "java": ">=25"
  }
}
```

## authors

juicefries

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-10