# 模组入口点

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleEntrypoints.md)

入口点描述模组在运行时从哪里开始执行。

入口点分为两种：

- `main`：主入口，服务端与客户端都会执行。
- `client`：客户端入口，只在客户端执行。

一个模组可以只声明其中一种，也可以同时声明两种。

## 声明方式

在 `mod.json` 的 `entrypoints` 中填写：

- 单个入口可以写成字符串，也可以写成字符串数组。
- 数组按顺序执行。
- 同一入口种类内重复的类名会被去重；`main` 与 `client` 之间不去重。

```json
{
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"]
  }
}
```

`main` 入口的类需要实现 `cn.jbge.api.ModInitializer`，`client` 入口的类需要实现 `cn.jbge.api.ClientModInitializer`。入口类还需要是 `public`、非抽象的普通类，并提供公开无参构造。

## 执行时机

默认加载器先按依赖排序，再按阶段初始化：

1. `main` 阶段：所有模组的 `main` 入口按加载顺序执行。
2. `client` 阶段：`main` 阶段结束后，客户端加载器再按加载顺序执行所有模组的 `client` 入口。

`DesktopModLoader(false)` 只执行 `main` 阶段，不执行 `client` 入口。

## 没有入口或只有客户端入口

没有声明任何入口的模组仍然会被发现、排序，并由桌面宿主写入 `mods/index.json`，但不会被初始化，日志会提示 `discovered but not initialized`。

只声明了 `client` 入口的模组在非客户端加载器上不会被初始化。

## 类加载

入口类在真正执行对应阶段时才通过 `Class.forName` 加载，不会在发现阶段提前加载。因此只要某个宿主不执行 `client` 阶段，客户端入口引用的客户端类就不会在该宿主上被加载。

入口类找不到、没有实现对应接口、无法实例化，或者 `onInitialize()` 抛出 `RuntimeException`，都会使加载失败并抛出 `ModLoadException`；错误信息会带上模组 ID、入口种类、类名中的相关部分。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
