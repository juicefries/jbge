# 模组依赖

若需要英文版请见 [English](/docs/en_US/api/mod/0.0.1/ModuleDependency.md)

## 简介

该节用于描述模组如何添加依赖,同时说明一些东西。

在`JBGE`原生提供的模组中目前分别有:`jbge`,`jbge-sml`,`jbge-saa`
共三种，
其中`jbge`不可禁用，其属于原生内容所以模组隐式包含它。

## 示范

通常仅需在`json`侧编写即可，在模组加载器解析时将会根据依赖情况来决定顺序。

通常仅需在`depends`中描述即可,若不依赖其它模组，则无需写。

添加模组依赖仅需写入`libs`字段，该字段属于数组类型。

`depends`中还有两个保留键与模组依赖无关：`"jbge"`表示引擎版本，`"java"`表示`JDK`版本。
`"jbge"`这个名字虽然与原生模组`jbge`相同，但它指的是引擎本身，不是对`jbge`模组的依赖。

通常模组对于`jbge`会直接包含，基本无需写入。

````json
{
  "depends" : {
    "libs" : [
      {
        "id" : "java-block-game-engine",
        "version" : "0.0.1",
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

juicefries

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-10
