# 模组简介

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleIntroduction.md)

本目录描述 0.0.4 的模组 API。`JBGE` 自身也以模组形式提供内容。

从 0.0.2 开始，模组按入口分侧：声明 `main` 入口的模组在服务端与客户端都会初始化，声明 `client` 入口的模组只在客户端初始化。一个模组可以同时声明两种入口。

## 入口示例

用于让加载器能够找到并加载模组。

### Java 侧

入口类需要实现对应接口，供加载器反射加载。

- 非抽象类，不是接口。
- 提供公开无参构造。
- 可见性为 `public`。
- 在 JPMS 下可正常访问。

主入口实现 `ModInitializer`：

```java
package org.example;

import cn.jbge.api.ModInitializer;

public final class ExampleMod implements ModInitializer {

    @Override
    public void onInitialize() {
        // 模组的初始化入口
    }
}
```

客户端入口实现 `ClientModInitializer`，只会在客户端执行：

```java
package org.example;

import cn.jbge.api.ClientModInitializer;

public final class ExampleClientMod implements ClientModInitializer {

    @Override
    public void onInitialize() {
        // 客户端初始化入口
    }
}
```

### JSON 侧

模组描述文件为 `data/<目录>/mod.json`。内置模组由加载器通过 `AssetsManager` 扫描并读取；外部模组放在 `<home>/mods/*.jar`，加载器扫描 jar 内的 `data/<目录>/mod.json`。`id` 取自 JSON，和目录名无关。

默认加载器当前读取的字段：

- `id`：模组 ID，必填；重复会导致加载失败。
- `version`：版本字符串，可省略，默认为空字符串。
- `entrypoints`：入口点，`main` 和 `client` 各可以是字符串或字符串数组。
- `depends.libs[].id`：依赖的模组 ID 列表。

`writtenName`、`authors`、`licenses` 等描述性字段当前不被默认加载器读取。

```json
{
  "id": "example-mod",
  "version": "0.0.4",
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"]
  },
  "depends": {
    "libs": []
  }
}
```

入口点的执行规则见[模组入口点](ModuleEntrypoints.md)，依赖写法见[模组依赖](ModuleDependency.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
