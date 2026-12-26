# 模组依赖

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleDependency.md)

默认加载器 `DesktopModLoader` 在加载前按依赖关系排序。依赖写在 `mod.json` 的 `depends.libs` 中。

## 声明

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

默认加载器当前只读取 `libs[].id`。`version`、`schemaVersion` 不参与校验或排序；`jbge`、`java` 等键当前也不被读取。

## 规则

- 核心模组 `java-block-game-engine` 必须存在，并固定排在加载顺序第一位。
- 其他模组按 `libs[].id` 的依赖关系排序。
- 缺少依赖时加载失败，抛出 `ModLoadException`，错误信息列出缺失的依赖。
- 依赖成环时加载失败，抛出 `ModLoadException`，错误信息列出剩余模组。
- 模组 ID 重复时同样加载失败。

不依赖其它模组时可以不写 `depends`，或者让 `libs` 为空数组。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
