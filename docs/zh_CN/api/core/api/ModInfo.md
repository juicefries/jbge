# ModInfo

若需要英文版请见 [English](/docs/en_US/api/core/api/ModInfo.md)

`cn.jbge.api.ModInfo`

一个已加载模组的信息，也是 `mods/index.json` 中 `mods` 数组的元素。普通数据类。

## 构造

- `new ModInfo()`：各字段为默认值。
- `new ModInfo(String id, String version, String source)`：设置 `id`、`version`、`source`。

## 字段与访问器

| 字段 | 默认值 | 访问器 |
| --- | --- | --- |
| `String id` | `null` | `getId()` / `setId(String)` |
| `String version` | `null` | `getVersion()` / `setVersion(String)` |
| `Map<String, List<String>> entrypoints` | 空 `LinkedHashMap` | `getEntrypoints()` / `setEntrypoints(Map)`（传 `null` 时重置为空） |
| `String source` | `null` | `getSource()` / `setSource(String)` |
| `List<String> dependencies` | 空 `ArrayList` | `getDependencies()` / `setDependencies(List)`（传 `null` 时重置为空） |
| `int order` | `0` | `getOrder()` / `setOrder(int)` |
| `boolean initialized` | `false` | `isInitialized()` / `setInitialized(boolean)` |

`entrypoints` 的键是入口种类（如 `main`、`client`），值是入口类名列表。`dependencies` 保存依赖的模组 ID。`source` 是 `builtin` 或 `mods/xxx.jar` 这类来源标记。

`toString()` 返回 `id@version`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
