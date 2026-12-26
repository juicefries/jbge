# Module Dependency

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleDependency.md)

The default loader `DesktopModLoader` sorts mods by dependencies before loading them. Dependencies are written in `depends.libs` of `mod.json`.

## Declaration

```json
{
  "depends": {
    "libs": [
      {
        "id": "example-lib",
        "version": "0.0.3",
        "schemaVersion": 1
      }
    ]
  }
}
```

The default loader currently reads only `libs[].id`. `version` and `schemaVersion` do not participate in validation or sorting; keys such as `jbge` and `java` are currently not read either.

## Rules

- The core mod `java-block-game-engine` must exist and is always the first in load order.
- Other mods are sorted by their dependencies in `libs[].id`.
- A missing dependency fails loading with `ModLoadException`; the message lists the missing dependencies.
- A dependency cycle fails loading with `ModLoadException`; the message lists the remaining mods.
- A duplicate mod ID also fails loading.

When a mod depends on no other mod, `depends` may be omitted or `libs` may be an empty array.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
