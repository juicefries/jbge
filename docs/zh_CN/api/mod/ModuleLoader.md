# 模组加载器

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleLoader.md)

## 简介

模组加载器负责发现模组、解析依赖顺序并执行入口点。

加载器本身也是可替换的：一个加载器由`data/<loader id>/mod_loader.json`描述，
同一个时间最多只有一个加载器生效。

## 加载器描述

文件位置为`data/you_loader/mod_loader.json`，放在加载器jar中。

````json
{
  "name" : "DesktopModLoader",
  "authors" : ["juicefries"],
  "version" : "0.0.2",
  "description" : "JBGE's default desktop mod loader.",
  "licenses" : {
    "license" : "MIT"
  },
  "entrance" : "cn.jbge.client.DesktopModLoader"
}
````

参数：

* `name` 加载器名称。
* `version` 加载器版本。
* `description` 描述。
* `authors` 作者。
* `licenses` 许可证。
* `entrance` 实现`cn.jbge.api.ModLoader`的入口类。

## 替换方式

启动时按以下顺序选择加载器：

1. 扫描`<home>/ModLoader/`下的jar，按文件名排序，第一个包含`mod_loader.json`的生效。
2. 若`<home>/ModLoader/loader.json`中把某个jar写进了`disabled`数组，则跳过它。
3. 若没有可用的jar，则使用内置的`DesktopModLoader`。

## ModLoader 接口

````java
List<ModInfo> load(AssetsManager assets, Path home);
````

加载器通过`AssetsManager`读取资源，返回按加载顺序排列的模组列表。

## 默认加载器

`DesktopModLoader`的行为：

* 扫描内置的`data/*/mod.json`。
* 扫描`<home>/mods/*.jar`中的`data/*/mod.json`。
* 按`depends.libs[].id`做依赖排序，核心模组`java-block-game-engine`固定第一。
* 先执行`main`入口，再执行`client`入口（仅客户端）。
* 把结果交给宿主，由宿主（`DesktopClientBootstrap`）写入`<home>/mods/index.json`。

`DesktopModLoader`的构造参数`clientSide`表示当前宿主是否客户端，默认为`true`。

## index.json

````json
{
  "schemaVersion" : 1,
  "loader" : {
    "name" : "DesktopModLoader",
    "version" : "0.0.2",
    "source" : "builtin",
    "entrance" : "cn.jbge.client.DesktopModLoader"
  },
  "mods" : [
    {
      "id" : "java-block-game-engine",
      "version" : "0.0.2",
      "entrypoints" : {
        "main" : ["cn.jbge.JavaBlockGameEngine"]
      },
      "source" : "builtin",
      "dependencies" : [],
      "order" : 0,
      "initialized" : true
    }
  ]
}
````

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-12
