# 模组加载器

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleLoader.md)

模组加载器负责发现模组、解析依赖顺序并执行入口点。

加载器可以替换：一个加载器由 `data/<loader id>/mod_loader.json` 描述，同一时间最多只有一个加载器生效。

## 加载器描述

文件位置为 `data/<loader id>/mod_loader.json`，放在加载器 jar 中或作为内置类路径资源提供。

```json
{
  "name": "DesktopModLoader",
  "version": "0.0.3",
  "entrance": "cn.jbge.client.launcher.DesktopModLoader"
}
```

| 字段 | 说明 |
| --- | --- |
| `name` | 加载器显示名。为空时，jar 回退为文件名，内置加载器回退为目录名。 |
| `version` | 版本，可省略，默认空字符串。 |
| `entrance` | 入口类全名，必须实现 `cn.jbge.api.ModLoader`。 |

启动器当前只读取以上三个字段，不读取 `authors`、`description`、`licenses` 等字段。

## 选择顺序

`DesktopClientBootstrap` 启动时：

1. 扫描 `<home>/ModLoader/` 下的 `.jar`，按文件名排序；跳过 `<home>/ModLoader/loader.json` 中 `disabled` 数组列出的文件名。
2. 第一个含 `data/<id>/mod_loader.json` 且描述有效的 jar 生效；它的入口类用独立的 `URLClassLoader` 加载（父加载器为启动器类加载器）。
3. 没有可用 jar 时，使用内置的 `DesktopModLoader`（从类路径的 `data/<id>/mod_loader.json` 查找）。

入口类需要实现 `ModLoader` 并提供无参构造。找不到加载器或加载模组失败时，桌面启动入口记录错误并结束进程。

## ModLoader 接口

```java
List<ModInfo> load(AssetsManager assets, Path home);
```

通过 `assets` 读取资源，`home` 是运行时目录，返回按加载顺序排列的模组列表；加载失败时抛出 `RuntimeException`。接口说明见 [ModLoader](../core/api/ModLoader.md)。

## 默认加载器 DesktopModLoader

`cn.jbge.client.launcher.DesktopModLoader` 是桌面客户端的内置加载器。

- `new DesktopModLoader()`：`clientSide = true`，会执行 `main` 和 `client` 两个阶段。
- `new DesktopModLoader(boolean clientSide)`：指定是否执行 `client` 阶段。
- `CORE_MOD_ID` = `"java-block-game-engine"`、`MAIN_ENTRYPOINT` = `"main"`、`CLIENT_ENTRYPOINT` = `"client"`。

`load(AssetsManager, Path)` 的行为：

1. `assets` 必须是 `DesktopAssetsManager`，否则抛 `ModLoadException`。
2. 扫描内置模组：通过 `assets.list("data")` 找到各 `data/<目录>/mod.json` 并读取。
3. 扫描外部模组：读取 `<home>/mods/` 下的 `*.jar`，按文件名排序；每个 jar 内取路径排序后的第一个 `data/<目录>/mod.json`（有多个时会记录警告）。为每个 jar 创建 `URLClassLoader`（父加载器为 `DesktopModLoader` 的类加载器）并登记到 `assets`。
4. 模组 ID 取自 JSON 的 `id`；缺失、重复都会被拒绝。
5. 按 `depends.libs[].id` 排序：核心模组 `java-block-game-engine` 必须存在并固定第一，其余按依赖顺序排列，缺失依赖或成环抛 `ModLoadException`。`ModInfo.order` 从 0 开始按结果顺序写入。
6. 先执行所有模组的 `main` 入口（`ModInitializer`），`clientSide` 为 `true` 时再执行所有 `client` 入口（`ClientModInitializer`）。同一阶段内按模组顺序、模组内入口数组顺序执行。入口类用各自 jar 的类加载器加载（内置模组用 `DesktopModLoader` 的类加载器）。
7. 没有入口的模组不会被初始化；只声明 `client` 入口的模组在 `clientSide = false` 时不会被初始化。
8. 返回 `List<ModInfo>`，其中的 `initialized` 标记表示是否成功执行过入口。

加载失败统一抛出 `ModLoadException`（`RuntimeException` 的子类）。

## index.json

桌面宿主在加载成功后写入 `<home>/mods/index.json`（内容没变化时不重写），记录当前加载器和所有已发现模组：

```json
{
  "schemaVersion": 1,
  "loader": {
    "name": "DesktopModLoader",
    "version": "0.0.3",
    "source": "builtin",
    "entrance": "cn.jbge.client.launcher.DesktopModLoader"
  },
  "mods": [
    {
      "id": "java-block-game-engine",
      "version": "0.0.3",
      "entrypoints": {
        "main": ["cn.jbge.JavaBlockGameEngine"]
      },
      "source": "builtin",
      "dependencies": [],
      "order": 0,
      "initialized": true
    }
  ]
}
```

- `loader.source`：内置加载器为 `builtin`，外部加载器为 `ModLoader/<文件名>`。
- `mods[].source`：内置模组为 `builtin`，外部模组为 `mods/<文件名>`。
- `mods[].entrypoints`：只包含实际声明且非空的入口种类。
- `mods[].dependencies`：依赖的模组 ID 列表。

`ModIndex`、`LoaderInfo` 是 index.json 对应的数据类；`ModInfo` 的字段见 [ModInfo](../core/api/ModInfo.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
