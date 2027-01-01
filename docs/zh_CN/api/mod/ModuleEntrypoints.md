# 模组入口点

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleEntrypoints.md)

入口点描述模组在运行时从哪里开始执行。

入口点分为三种：

- `main`：主入口，客户端与服务端宿主都会执行。
- `client`：客户端入口，只在客户端宿主执行。
- `server`：服务端入口，只在服务端宿主执行。

一个模组可以只声明其中一种，也可以同时声明多种。

## 环境与入口的关系

`mod.json` 的 `environment` 先决定模组是否会被发现和加载：

- `*`（`EnvironmentType.All`）：客户端和服务端宿主都可以加载。
- `client`（`EnvironmentType.Client`）：只在客户端宿主加载；服务端不会发现该模组。
- `server`（`EnvironmentType.Server`）：只在服务端宿主加载；客户端不会发现该模组。

通过环境过滤后，宿主只执行它能执行的入口阶段：客户端宿主执行 `main`，再执行 `client`；服务端宿主执行 `main`，再执行 `server`。`EnvironmentType.of` 也接受枚举中声明的别名（例如 `all`、`Client`、`SERVER`）。

## 声明方式

在 `mod.json` 的 `entrypoints` 中填写：

- 单个入口可以写成字符串，也可以写成字符串数组。
- 数组按顺序执行。
- 同一入口种类内重复的类名会被去重；不同入口种类之间不去重。
- 默认加载器读取 `main`、`client`、`server` 三类入口。

```json
{
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"],
    "server": ["org.example.ExampleServerMod"]
  }
}
```

- `main` 入口的类需要实现 `cn.jbge.api.ModInitializer`。
- `client` 入口的类需要实现 `cn.jbge.api.ClientModInitializer`。
- `server` 入口的类需要实现 `cn.jbge.api.ServerModInitializer`。

入口类还需要是 `public`、非抽象的普通类，并提供公开无参构造。

## 执行时机

默认加载器先按依赖排序，再按阶段初始化：

1. `main` 阶段：所有模组的 `main` 入口按加载顺序执行。
2. 客户端宿主执行 `client` 阶段；服务端宿主执行 `server` 阶段。

因此：

- `new DesktopModLoader()` 使用 `EnvironmentType.Client`，执行 `main` 和 `client` 阶段。
- `new DesktopModLoader(false)` 或 `new DesktopModLoader(EnvironmentType.Server)` 使用 `EnvironmentType.Server`，执行 `main` 和 `server` 阶段。

## 没有可用入口的模组

没有声明任何入口的模组仍然会被发现、排序，并由桌面宿主写入 `mods/index.json`，但不会被初始化，日志会提示 `has no entry point, discovered but not initialized`。

只声明了 `client` 入口、但 `environment` 为 `*` 的模组在服务端宿主上仍会被发现，但没有可执行的入口，也不会被初始化，并会记录一条提示日志。`environment` 为 `client` 的模组则会在服务端发现阶段直接被过滤掉。

## 类加载

入口类在真正执行对应阶段时才通过 `Class.forName` 加载，不会在发现阶段提前加载。因此只要某个宿主不执行 `client` 阶段，客户端入口引用的客户端类就不会在该宿主上被加载。

入口类找不到、没有实现对应接口、无法实例化，或者 `onInitialize()` 抛出 `RuntimeException`，都会使加载失败并抛出 `ModLoadException`；错误信息会带上模组 ID、入口种类、类名中的相关部分。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
