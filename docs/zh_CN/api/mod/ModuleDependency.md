# 模组依赖

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleDependency.md)

## 简介

该节用于描述模组如何添加依赖,同时说明一些东西。

在`JBGE`原生提供的模组中目前分别有:`java-block-game-engine`（引擎）、`jbge-standard-material-library`（标准材质库）、`jbge-survival-and-adventure`（生存与冒险）
共三种，其中`java-block-game-engine`不可禁用，其属于原生内容所以模组隐式包含它。

从 0.0.2 开始，`jbge-standard-material-library`与`jbge-survival-and-adventure`不再内置在核心中，
它们作为独立模组分发，需要时放到`mods/`目录即可。

## 示范

通常仅需在`mod.json`中编写即可，在模组加载器解析时将会根据依赖情况来决定顺序。

通常仅需在`depends`中描述即可,若不依赖其它模组，则无需写。

添加模组依赖仅需写入`libs`字段，该字段属于数组类型。

`depends`中还有两个保留键与模组依赖无关：`"jbge"`表示引擎版本，`"java"`表示`JDK`版本。
这两个键指的是引擎与`JDK`本身，不是对模组的依赖（引擎模组的 ID 是`java-block-game-engine`）。
`"jbge"`的值可以写`~all`，表示支持所有引擎版本。
当前加载器只读取`libs[].id`用于排序，`jbge`/`java`两个保留键暂不校验版本。

模组之间的依赖按`libs[].id`记录并参与排序，缺失依赖时加载失败并报错。

````json
{
  "depends" : {
    "libs" : [
      {
        "id" : "jbge-standard-material-library",
        "version" : "0.0.2",
        "schemaVersion" : 1
      },
      {
        "id" : "example-lib",
        "version" : "1.0.0",
        "schemaVersion" : 1
      }
    ]
  }
}
````

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-12
