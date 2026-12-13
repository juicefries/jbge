# Module Dependency

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleDependency.md)

## Introduction

This section describes how a mod adds dependencies, and explains a few things about it.

Among the mods natively provided by `JBGE`, there are currently three: `java-block-game-engine` (engine), `jbge-standard-material-library` (standard materials) and `jbge-survival-and-adventure` (survival and adventure).
`java-block-game-engine` cannot be disabled, because it is native content, so mods implicitly include it.

Starting with 0.0.2, `jbge-standard-material-library` and `jbge-survival-and-adventure` are no longer bundled with the core.
They are distributed as separate mods; put them into the `mods/` directory when needed.

## Example

Usually you only need to write it in `mod.json`; when the mod loader parses it, it will decide the order based on the dependencies.

Usually it is enough to describe it in `depends`; if the mod does not depend on other mods, there is no need to write anything.

To add a mod dependency, you only need to write the `libs` field, which is of array type.

`depends` also has two reserved keys unrelated to mod dependencies: `"jbge"` is the engine version, and `"java"` is the `JDK` version.
Both keys refer to the engine and `JDK` themselves, not to mods (the engine mod id is `java-block-game-engine`).
The value of `"jbge"` may be `~all`, meaning every engine version is supported.
The loader currently only reads `libs[].id` for sorting; the `jbge`/`java` reserved keys are not version-checked yet.

Dependencies between mods are recorded in `libs[].id` and participate in sorting; a missing dependency fails the load with an error.

```json
{
  "depends" : {
    "libs" : [
      {
        "id" : "jbge-standard-material-library",
        "version" : "0.0.2",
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

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-12
