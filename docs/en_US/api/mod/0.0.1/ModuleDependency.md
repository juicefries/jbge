# Module Dependency

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/0.0.1/ModuleDependency.md)

## Introduction

This section describes how a mod adds dependencies, and explains a few things about it.

Among the mods natively provided by `JBGE`, there are currently three: `jbge`, `jbge-sml` and `jbge-saa`.
`jbge` cannot be disabled, because it is native content, so mods implicitly include it.

## Example

Usually you only need to write it on the `json` side; when the mod loader parses it, it will decide the order based on the dependencies.

Usually it is enough to describe it in `depends`; if the mod does not depend on other mods, there is no need to write anything.

To add a mod dependency, you only need to write the `libs` field, which is of array type.

`depends` also has two reserved keys unrelated to mod dependencies: `"jbge"` is the engine version, and `"java"` is the `JDK` version.
The name `"jbge"` is the same as the native `jbge` mod, but it refers to the engine itself, not to a dependency on the `jbge` mod.

Mods usually include `jbge` directly, so there is basically no need to write it.

```json
{
  "depends" : {
    "libs" : [
      {
        "id" : "java-block-game-engine",
        "version" : "0.0.1",
        "schemaVersion" : 1
      },
      {
        "id" : "example-lib",
        "version" : "1.0.0",
        "schemaVersion" : 1
      }
    ]
  }
}
```

## authors

juicefries

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-10
