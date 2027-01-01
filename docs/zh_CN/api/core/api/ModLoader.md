# ModLoader

若需要英文版请见 [English](/docs/en_US/api/core/api/ModLoader.md)

`cn.jbge.api.ModLoader`

模组加载器接口，把加载过程拆分为发现、校验和初始化。

## 入口种类常量

| 常量 | 值 | 说明 |
| --- | --- | --- |
| `ENTRYPOINT_MAIN` | `"main"` | 所有宿主环境都会执行的入口。 |
| `ENTRYPOINT_CLIENT` | `"client"` | 只在客户端宿主执行的入口。 |
| `ENTRYPOINT_SERVER` | `"server"` | 只在服务端宿主执行的入口。 |

## 加载方法

```java
List<ModInfo> discover(AssetsManager assets, Path home);
void initialize(List<ModInfo> mods);
default List<ModInfo> load(AssetsManager assets, Path home);
```

- `discover`：扫描并校验清单、按环境过滤、检查 Java 与依赖兼容性，并解析依赖顺序；不执行任何入口。
- `initialize`：初始化 `discover` 返回的模组；先执行所有 `main` 入口，再根据宿主环境执行 `client` 或 `server` 入口。
- `load`：默认实现等价于依次调用 `discover` 和 `initialize`，返回按加载顺序排列的模组列表。

加载失败时抛出 `RuntimeException`（默认实现使用 `ModLoadException`）。

## 环境与清单

```java
default EnvironmentType getEnvironmentType();
default boolean isClient();
default boolean isServer();
default Map<String, ModManifest> getManifests();
default ModManifest getManifest(String modId);
```

- `getEnvironmentType()` 默认返回 `EnvironmentType.Client`；默认加载器会根据构造参数返回 `Client` 或 `Server`。
- `isClient()` / `isServer()` 分别判断是否为 `EnvironmentType.Client` / `EnvironmentType.Server`。
- `getManifests()` 返回最近一次发现得到的清单（以模组 ID 为键）；`getManifest(id)` 返回指定模组的清单，不存在时返回 `null`。接口默认返回空映射。
- 默认实现不会解析清单，提供完整清单属于具体加载器的职责。

## 嵌套类型

```java
record ModDependency(String version, List<String> compatibleVersions) {}
```

`ModDependency` 描述清单中的版本依赖：`version` 是构建时基于的版本；`compatibleVersions` 是额外兼容的版本列表。构造时会规范化 `null`：版本变为空字符串，兼容列表变为空列表。

```java
record ModManifest(
    int schemaVersion,
    String id,
    String writtenName,
    List<String> abbreviation,
    String version,
    List<String> description,
    List<String> authors,
    Map<String, String> contact,
    Map<String, String> licenses,
    EnvironmentType environment,
    Map<String, List<String>> entrypoints,
    Map<String, ModDependency> dependencies,
    String javaConstraint
) {}
```

`ModManifest` 是校验后的完整清单：

- 列表、映射和 `environment` 为空时会规范化为空集合或 `EnvironmentType.All`；
- `dependencies` 不包含 `java` 约束，后者单独保存在 `javaConstraint` 中（不存在时为 `null`）；
- `entrypoints` 的键是入口种类（`main`、`client`、`server`），值是入口类名列表；
- 该记录是不可变数据视图，完整清单通过这些方法读取，而不是写入 `ModInfo`。

默认的桌面加载器与加载规则见[模组加载器](../../mod/ModuleLoader.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
