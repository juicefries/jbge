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

`entrypoints` 的键是入口种类（`main`、`client`、`server`），值是入口类名列表；默认加载器只为清单中实际声明且非空的入口种类添加键。`dependencies` 保存依赖的模组 ID，即清单 `depends` 中除 `java` 外的键；具体版本约束和完整清单不在这里，通过 `ModLoader.getManifest(id)` 或 `ModLoader.getManifests()` 读取 `ModManifest`。`source` 是 `builtin` 或 `mods/xxx.jar` 这类来源标记。

`order` 是加载顺序（从 0 开始，核心模组 `jbge` 排在最前）；`initialized` 表示该模组在当前宿主上是否已完成初始化。默认加载器在初始化后写入这些值，并据此生成 `mods/index.json`。

`toString()` 返回 `id@version`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
