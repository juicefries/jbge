# 模组依赖

若需要英文版请见 [English](/docs/en_US/api/mod/ModuleDependency.md)

默认加载器 `DesktopModLoader` 在加载前读取 `mod.json` 的 `depends`，校验版本约束，再按依赖关系排序。

## 声明

```json
{
  "depends": {
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    },
    "java": ">=${java}",
    "example-lib": {
      "version": "1.2.0",
      "compatible_version": ["1.1.0", "1.3.0"]
    }
  }
}
```

- 键 `java` 的值是 Java 版本约束字符串，不参与模组排序，也不计入 `ModInfo.dependencies`。
- 其余每个键都是被依赖的模组 ID，值必须是对象，包含必填的 `version` 和可选的 `compatible_version` 数组。省略 `compatible_version` 等价于空数组。
- 旧版的 `depends.libs` 数组已不再读取；默认加载器会把它当作无效的依赖对象并抛出 `ModLoadException`。
- 不依赖其他模组时可以省略 `depends` 或让它为空对象。

## Java 版本约束

`depends.java` 例如 `>=25`。默认加载器会按 `Runtime.version().feature()` 取得当前 Java 主版本，并支持以下比较运算符：

- `>=`、`<=`、`>`、`<`；
- `=` 或 `==`（不写运算符时也按相等处理）。

多个条件可以用空白或逗号分隔，必须全部满足。约束不满足或写法无效时抛出 `ModLoadException`，错误信息会带上模组 ID。

构建时 `${java}` 会被替换为构建 JDK 的主版本；例如当前写入 `">=25"`，运行时 Java 主版本也必须满足该约束。

## jbge 依赖与兼容版本

`depends.jbge` 使用 `jbge.version` 和 `jbge.compatible_version` 描述模组所兼容的 JBGE 版本。加载时使用以下规则判断兼容性：

```text
当前 JBGE 版本 == version
或 当前 JBGE 版本 ∈ compatible_version
或 version ∈ 当前 JBGE 的兼容版本列表（Version.getCompatibleVersion()）
```

也就是：

- 当前 JBGE 正好是模组构建时的版本时直接通过；
- 高版本或低版本 JBGE 加载另一个版本的模组时，模组可以在 `compatible_version` 中显式声明自己兼容对方；
- 较新的 JBGE 也可以通过 `Version.getCompatibleVersion()` 声明自己兼容旧模组所基于的版本。

`version` 和 `compatible_version` 的常见来源是构建占位符：

- `"version": "${version}"` 在构建时替换为项目版本，当前为 `0.0.5`；
- `"compatible_version": ["${compatibles}"]` 在构建时删除占位元素并填入当前兼容版本列表；已有数组元素会保留并去重；
- 兼容版本列表来自根构建脚本的 `jbgeCompatibleVersions`，当前为空列表，因此默认产物中得到 `"compatible_version": []`。

Java 字段若要接收兼容版本数组，必须声明为 `String[]` 并标注 `@BuildTimeFill(Fields.COMPATIBLES)`；如果字段不是字符串数组，构建不会给它赋值。详见 [BuildTimeFill](../core/api/BuildTimeFill.md) 和 [Fields](../core/api/Fields.md)。

## 其他模组依赖

`depends.<modId>` 的目的是声明对其他已加载模组的依赖。加载器会比较：

- 被依赖模组的实际版本是否等于声明的 `version`；
- 或被依赖模组的实际版本是否在声明的 `compatible_version` 数组中。

不满足时抛出 `ModLoadException`，错误信息会列出模组 ID、所需版本、兼容列表与实际版本。

## 排序与错误规则

- 核心模组 `jbge` 必须存在，并固定排在加载顺序第一位。
- 除 `java` 外的所有依赖键都参与排序与缺失检查。
- 缺少依赖时加载失败，抛出 `ModLoadException`，错误信息列出缺失的依赖。
- 依赖成环时加载失败，抛出 `ModLoadException`，错误信息列出剩余模组。
- 模组 ID 重复时同样加载失败。

`ModInfo.dependencies` 保存清单中模组依赖键的列表（不含 `java`）；完整依赖对象和兼容列表通过 `ModLoader.getManifest(id)` 取得的 `ModLoader.ModManifest` 查看。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
