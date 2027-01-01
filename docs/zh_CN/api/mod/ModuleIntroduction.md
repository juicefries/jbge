# 模组简介

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleIntroduction.md)

本目录描述 0.0.5 的模组 API。`JBGE` 自身也以模组形式提供内容：`jbge`、`jbge-client`、`jbge-server` 都是模组；其中核心模组 `jbge` 通过 `main` 入口提供引擎内容。

模组可以按入口点分侧：`main` 入口在客户端与服务端宿主上都会执行；`client` 入口只在客户端宿主执行；`server` 入口只在服务端宿主执行。一个模组可以同时声明多种入口。清单中的 `environment` 还会在实际加载前决定这个模组是否属于当前宿主环境。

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

服务端入口实现 `ServerModInitializer`，只会在服务端执行：

```java
package org.example;

import cn.jbge.api.ServerModInitializer;

public final class ExampleServerMod implements ServerModInitializer {

    @Override
    public void onInitialize() {
        // 服务端初始化入口
    }
}
```

### JSON 侧

模组描述文件为 `data/<目录>/mod.json`。内置模组由加载器通过 `AssetsManager` 扫描并读取；外部模组放在 `<home>/mods/*.jar`，加载器扫描 jar 内的 `data/<目录>/mod.json`。`id` 取自 JSON，和目录名无关。

#### 清单字段

0.0.5 的默认加载器会读取并校验以下字段：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `schemaVersion` | 是 | 清单格式版本，目前必须为 `1`。 |
| `id` | 是 | 模组 ID；重复会导致加载失败。 |
| `writtenName` | 否 | 显示名称，缺省为 `id`。 |
| `abbreviation` | 否 | 别名列表，字符串或字符串数组。 |
| `version` | 是 | 模组版本字符串。 |
| `description` | 否 | 描述文本或描述文本数组。 |
| `authors` | 否 | 作者，字符串或字符串数组。 |
| `contact` | 否 | 联系信息对象，值必须是字符串。 |
| `licenses` | 否 | 许可证信息对象，值必须是字符串。 |
| `environment` | 否 | 加载环境：`*`、`client` 或 `server`，缺省为 `*`；解析由 `EnvironmentType.of` 负责。 |
| `entrypoints` | 否 | 入口点对象，可包含 `main`、`client`、`server`，每种入口可以是字符串或字符串数组。 |
| `depends` | 否 | 依赖声明对象，详见[模组依赖](ModuleDependency.md)。 |

加载器会把清单的完整内容保存为 `ModLoader.ModManifest`，可通过 `ModLoader.getManifests()` 或 `getManifest(id)` 获取。`ModInfo` 仍是 `mods/index.json` 的精简索引数据。

`depends` 中模组依赖使用对象形式：

```json
{
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}"
  }
}
```

`depends.libs` 是旧版清单字段，0.0.5 默认加载器不再读取；继续使用会被当作无效的依赖对象。

#### 完整示例与构建期填充

```json
{
  "schemaVersion": 1,
  "id": "example-mod",
  "writtenName": "Example Mod",
  "abbreviation": ["example"],
  "version": "${version}",
  "description": ["An example mod."],
  "authors": ["Example Author"],
  "contact": {
    "homepage": "https://example.org/"
  },
  "licenses": {
    "license": "MIT"
  },
  "environment": "*",
  "entrypoints": {
    "main": "org.example.ExampleMod",
    "client": ["org.example.ExampleClientMod"],
    "server": ["org.example.ExampleServerMod"]
  },
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}"
  }
}
```

`mod.json` 和 `mod_loader.json` 会在构建时处理以下占位符：

- `${version}` → 项目版本（当前为 `0.0.5`）。
- `${java}` → 当前构建 JDK 的主版本（当前为 `25`）。
- `${mod_id}` → 当前模块的模组 ID。
- `${compatibles}` → 当前 JBGE 的兼容版本列表。若它作为 JSON 数组元素出现，元素会被删除并替换为列表中的版本；已有元素会保留并去重。

兼容版本列表由根构建脚本中的 `jbgeCompatibleVersions` 维护，同一份列表也会通过 `@BuildTimeFill` 填入 `Version.compatibles`。占位符常量和 Java 字段填充规则分别见 [Fields](../core/api/Fields.md) 和 [BuildTimeFill](../core/api/BuildTimeFill.md)。

入口点的执行规则见[模组入口点](ModuleEntrypoints.md)，依赖与兼容性规则见[模组依赖](ModuleDependency.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
