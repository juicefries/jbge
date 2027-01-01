# 模组加载器

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleLoader.md)

模组加载器负责发现模组、读取并校验清单、过滤宿主环境、校验依赖兼容性、解析依赖顺序并执行入口点。

加载器可以替换：一个加载器由 `data/<loader id>/mod_loader.json` 描述，同一时间最多只有一个加载器生效。

## 加载器描述

文件位置为 `data/<loader id>/mod_loader.json`，放在加载器 jar 中或作为内置类路径资源提供。

```json
{
  "name": "JBGE Default Mod Loader",
  "version": "${version}",
  "entrance": "cn.jbge.client.launcher.DesktopModLoader"
}
```

| 字段 | 说明 |
| --- | --- |
| `name` | 加载器显示名。为空时，jar 回退为文件名，内置加载器回退为目录名。 |
| `version` | 版本，可省略，默认空字符串；支持 `${version}` 等构建占位符。 |
| `entrance` | 入口类全名，必须实现 `cn.jbge.api.ModLoader`。 |

文件里还可以包含 `authors`、`description`、`licenses` 等描述字段；`DesktopClientBootstrap` 目前仍只读取 `name`、`version`、`entrance` 三个字段。内置默认加载器的显示名是 `JBGE Default Mod Loader`，版本为 `0.0.5`。

## 选择顺序

`DesktopClientBootstrap` 启动时：

1. 扫描 `<home>/ModLoader/` 下的 `.jar`，按文件名排序；跳过 `<home>/ModLoader/loader.json` 中 `disabled` 数组列出的文件名。
2. 第一个含 `data/<id>/mod_loader.json` 且描述有效的 jar 生效；它的入口类用独立的 `URLClassLoader` 加载（父加载器为启动器类加载器）。
3. 没有可用 jar 时，使用内置的 `DesktopModLoader`（从类路径的 `data/<id>/mod_loader.json` 查找）。

入口类需要实现 `ModLoader` 并提供无参构造。找不到加载器或加载模组失败时，桌面启动入口记录错误并结束进程。

## ModLoader 接口

`cn.jbge.api.ModLoader` 将加载过程拆分为发现与初始化两个阶段，并提供默认的组合入口：

```java
List<ModInfo> discover(AssetsManager assets, Path home);
void initialize(List<ModInfo> mods);
default List<ModInfo> load(AssetsManager assets, Path home);
```

- `discover`：扫描清单、校验字段、过滤环境、检查 Java 与依赖兼容性、解析顺序；不执行任何入口。
- `initialize`：使用 `discover` 刚返回的模组列表，按宿主环境执行入口；先 `main`，再执行 `client`（客户端宿主）或 `server`（服务端宿主）。
- `load`：默认实现先调用 `discover`，再调用 `initialize`，返回 `List<ModInfo>`。

其他方法：

- `getEnvironmentType()`：返回 `EnvironmentType`，默认是 `EnvironmentType.Client`。
- `isClient()` / `isServer()`：宿主类型判断。
- `getManifests()` / `getManifest(String modId)`：读取最近一次发现得到的完整 `ModManifest`。
- 嵌套记录 `ModManifest`、`ModDependency`：保存完整清单元数据和依赖的版本/兼容列表。
- 入口种类常量：`ENTRYPOINT_MAIN`、`ENTRYPOINT_CLIENT`、`ENTRYPOINT_SERVER`。

完整接口说明见 [ModLoader](../core/api/ModLoader.md)。

## 默认加载器 DesktopModLoader

`cn.jbge.client.launcher.DesktopModLoader` 是桌面客户端内置的默认加载器；它也能以服务端环境运行，为后续服务端实现预留了统一加载路径。

- `new DesktopModLoader()`：使用 `EnvironmentType.Client`。
- `new DesktopModLoader(boolean clientSide)`：`true` 对应 `Client`，`false` 对应 `Server`。
- `new DesktopModLoader(EnvironmentType environment)`：接受 `Client` 或 `Server`；传入 `All` 会抛 `IllegalArgumentException`，传入 `null` 抛 `NullPointerException`。
- `new DesktopModLoader(String environment)`：通过 `EnvironmentType.of(String)` 解析，因此支持枚举声明的别名。
- 常量：`CORE_MOD_ID = "jbge"`、`MAIN_ENTRYPOINT = "main"`、`CLIENT_ENTRYPOINT = "client"`、`SERVER_ENTRYPOINT = "server"`。

### discover 的行为

1. `assets` 必须是 `DesktopAssetsManager`，否则抛 `ModLoadException`。
2. 扫描内置模组：通过 `assets.list("data")` 找到各 `data/<目录>/mod.json` 并读取。
3. 扫描外部模组：读取 `<home>/mods/` 下的 `*.jar`，按文件名排序；每个 jar 内取路径排序后的第一个 `data/<目录>/mod.json`（有多个时会记录警告）。为每个 jar 创建 `URLClassLoader`（父加载器为 `DesktopModLoader` 的类加载器），只有通过环境过滤的模组才会登记到 `assets`。
4. 读取并校验清单：`schemaVersion` 必须为 `1`，`id`、`version` 必填；类型错误的字段会抛出 `ModLoadException`。`id` 重复会被拒绝。
5. 过滤环境：`environment` 为 `All`/`*`、或等于当前宿主环境（`Client` 或 `Server`）的模组才加入本次加载；否则跳过。
6. 校验 `depends.java` 与各模组的版本兼容性，并按依赖关系排序：核心模组 `jbge` 必须存在，且在当前宿主环境下被加载；它固定排第一，其余模组按依赖键排序。缺失依赖、版本不兼容、成环或缺少核心模组都会抛 `ModLoadException`。
7. 写入 `ModInfo` 的 `order`（从 0 开始）、入口点、依赖列表；完整清单存入 `ModLoader.getManifest(s)`。
8. 返回按加载顺序排列的 `List<ModInfo>`；此时没有执行任何入口。

### initialize 的行为

1. 接收 `discover` 返回的模组列表，逐个找回对应的 `ModRecord`；传入不属于最近一次发现的模组时抛 `ModLoadException`。
2. 重新按传入顺序写入 `order`。
3. 先执行所有模组的 `main` 入口（`ModInitializer`）；然后客户端宿主执行 `client` 入口（`ClientModInitializer`），服务端宿主执行 `server` 入口（`ServerModInitializer`）。
4. 入口类在真正执行对应阶段时才加载：外部模组使用自己的 `URLClassLoader`，内置模组使用 `DesktopModLoader` 的类加载器；同一阶段内按模组顺序、模组内入口数组顺序执行。
5. 没有任何入口的模组不会被初始化；在宿主环境下没有可执行入口的模组会记录提示日志；入口找不到、接口不匹配、无法实例化或 `onInitialize()` 抛出 `RuntimeException` 时，统一抛 `ModLoadException`。

`load(AssetsManager, Path)` 依次执行 `discover` 与 `initialize`；所有加载失败统一表现为 `ModLoadException`（`RuntimeException` 的子类）。

## index.json

桌面宿主在加载成功后写入 `<home>/mods/index.json`（内容没变化时不重写），记录当前加载器和所有已发现模组。示例（0.0.5，客户端环境）：

```json
{
  "schemaVersion": 1,
  "loader": {
    "name": "JBGE Default Mod Loader",
    "version": "0.0.5",
    "source": "builtin",
    "entrance": "cn.jbge.client.launcher.DesktopModLoader"
  },
  "mods": [
    {
      "id": "jbge",
      "version": "0.0.5",
      "entrypoints": {
        "main": ["cn.jbge.JavaBlockGameEngine"]
      },
      "source": "builtin",
      "dependencies": ["jbge"],
      "order": 0,
      "initialized": true
    }
  ]
}
```

- `loader.source`：内置加载器为 `builtin`，外部加载器为 `ModLoader/<文件名>`。
- `mods[].source`：内置模组为 `builtin`，外部模组为 `mods/<文件名>`。
- `mods[].entrypoints`：只包含实际声明且非空的入口种类。
- `mods[].dependencies`：清单 `depends` 中除 `java` 外的依赖键列表（所以核心模组自身也会列出 `jbge`）。
- 客户端环境只包含通过环境过滤的模组，例如内置的 `jbge-server` 不会出现在客户端 `index.json` 中；服务端环境则相反。

`ModIndex`、`LoaderInfo` 是 index.json 对应的数据类；`ModInfo` 的字段见 [ModInfo](../core/api/ModInfo.md)。完整清单信息（`writtenName`、`description`、`authors`、`contact`、`licenses`、`environment` 及依赖版本范围）不进入 `ModInfo`，应通过 `ModLoader.getManifest(id)` / `getManifests()` 读取。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
