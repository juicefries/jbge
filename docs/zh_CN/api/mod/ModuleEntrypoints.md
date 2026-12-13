# 模组入口点

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleEntrypoints.md)

## 简介

入口点描述了模组在运行时从哪里开始执行。

从 0.0.2 开始，入口点分为两种：

* `main` 主入口，服务端与客户端都会执行。
* `client` 客户端入口，只在客户端执行。

一个模组可以只声明其中一种，也可以同时声明两种。

## 声明方式

在`mod.json`的`entrypoints`中填写：

* 单个入口可以写成字符串，也可以写成字符串数组。
* 数组中的入口按顺序执行。
* 同一个入口类只执行一次。

````json
{
  "entrypoints" : {
    "main" : "org.example.ExampleMod",
    "client" : ["org.example.ExampleClientMod"]
  }
}
````

`main`入口的类需要实现`cn.jbge.api.ModInitializer`，
`client`入口的类需要实现`cn.jbge.api.ClientModInitializer`。

## 执行时机

加载器先按依赖排序，再按阶段初始化：

1. `main`阶段：所有模组的`main`入口按顺序执行。
2. `client`阶段：`main`阶段结束后，客户端宿主再执行所有模组的`client`入口。

纯服务端宿主只会执行`main`阶段，不会触碰`client`入口。

## 没有入口的模组

没有声明任何入口的模组仍然会被发现、排序，并由宿主写入`mods/index.json`，
但不会被初始化，日志中会显示「discovered but not initialized」。

## 类加载

入口类在真正执行对应阶段时才会被加载，不会在发现阶段提前加载。
因此客户端模组放进服务端时，只要服务端不执行其`client`入口，就不会因为缺少客户端类而报错。

若入口类确实找不到，或没有实现对应接口，加载会失败并给出模组ID、入口种类与类名。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-12
