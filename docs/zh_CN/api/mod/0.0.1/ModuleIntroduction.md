# 模组简介

若需要英文版请见 [English](/docs/en_US/api/mod/0.0.1/ModuleIntroduction.md)

## 简介

该节用于描述`JBGE`本身的模组API。

在实际运行中`JBGE`其本身的原生内容也属于模组，
因为我觉得很有意思，所以干脆做成了模组形态。

## 入口示范

用于让程序能够在运行时找到并加载的基础示范。

若需要图标显示可以在`assets/you_mod/`位置放置一张`icon.png`即可

### java侧

通过实现接口,用来让程序反射加载。

实现类名称不限，但通常建议使用模组全名来写。

加载时对类的需求如下：

* 非抽象类
* 非接口
* 需要无参构造
* 可见性为`public`
* 在`JPMS`的情况下正常访问

建议直接写普通类就行。

````java
package org.example;

import cn.jbge.api.ModInitializer;

public final class ExampleMod implements ModInitializer {

    // 模组ID 留个常量就行
    public final static String MOD_ID = "example-mod";
    
    public ExampleMod() {
        
    }
    
    @Override
    public void onInitialize() {
        // 模组的入口 初始化方法
    }

}

````

### json侧

用于让程序能够找到并加载，基本上就是在这里指定入口类的位置进行加载。

文件需要放置到`data/you_mod/`的位置，名称固定为`mod.json`。

参数:

* `schemaVersion` 模式版本。
* `id` 模组ID，需要与运行时一致，用于归属。
* `writtenName` 书面名，基本就是配置中的模组称号。
* `abbreviation` 简称
* `version` 版本
* `description` 描述，至少要有一行描述，
换行可以增加一个原始用于避免写超长内容`\n`也行。

* `authors` 作者，可以写多个
* `contact` 联系，`homepage`写主页，`sources`源代码。
* `licenses` 许可证，指定多个许可证。
* `license` 许可，在只指定了一个时默认覆盖模组所有地方,
例如`license-assets`为资产许可，一次类推。
* `entrypoints` 入口点，`main`指向主要的模组初始化器。
* `depends` 依赖，其中`jbge`与`java`为保留键，分别指引擎版本与`JDK`版本（`~all`表示支持所有版本），并不依赖名为`jbge`的模组；模组之间的依赖写在`libs`中，见[模组依赖](/docs/zh_CN/api/mod/0.0.1/ModuleDependency.md)。
````json
{
  "schemaVersion" : 1,
  "id" : "example-mod",
  "writtenName" : "ExampleMod",
  "abbreviation" : ["example","Example"],
  "version" : "0.0.1",
  "description": ["This is a line of description."],
  "authors" : ["you"],
  "contact": {
    "homepage": "https://example.org/",
    "sources": "https://example.org/"
  },
  "licenses" : {
    "license" : "MIT"
  },
  "entrypoints" : {
    "main" : "org.example.ExampleMod"
  },
  "depends" : {
    "jbge" : "~0.0.1",
    "java": ">=25"
  }
}
````

## 作者

juicefries

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### 日期-2026-12-10