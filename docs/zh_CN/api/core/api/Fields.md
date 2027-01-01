# Fields

若需要英文版请见 [English](/docs/en_US/api/core/api/Fields.md)

`cn.jbge.api.Fields`

构建期占位符常量和字段引用表，配合 [BuildTimeFill](BuildTimeFill.md) 注解以及 `mod.json`、`mod_loader.json` 使用。该类不可实例化，或只用于提供静态常量。

## 常量

| 常量 | 占位符 | 构建时含义 |
| --- | --- | --- |
| `VERSION` | `${version}` | 当前项目版本；当前产物为 `0.0.5`。 |
| `COMPATIBLES` | `${compatibles}` | 当前 JBGE 的兼容版本列表；当前为空列表。 |
| `MOD_ID` | `${mod_id}` | 当前模块的模组 ID（读取自该模块的 `mod.json`）。 |
| `JAVA` | `${java}` | 构建时 JDK 的主版本；当前为 `25`。 |

`MOD_ID` 带有 `@ApiStatus.Experimental` 和 `@ApiSign.NotRecommended(since = "0.0.5")`，其余常量没有这两个标记。

## 使用方式

### 在 Java 字段上

```java
@BuildTimeFill(Fields.VERSION)
public final static String VERSION = "";

@BuildTimeFill(Fields.COMPATIBLES)
private final static String[] compatibles = {};
```

- `VERSION`、`JAVA`、`MOD_ID` 对应 `String` 字段；
- `COMPATIBLES` 对应 `String[]` 字段，字段类型不是字符串数组时构建不会赋值；
- 常量值（例如 `${compatibles}`）本身是字段引用的文本，构建器据此替换实际值。

### 在 JSON 中

```json
{
  "version": "${version}",
  "depends": {
    "java": ">=${java}",
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    }
  }
}
```

- `${version}`、`${java}`、`${mod_id}` 做普通文本替换；
- `${compatibles}` 作为数组元素出现时，会删除该元素并填入兼容版本列表中的元素；若数组原本还有别的元素，会保留并去重；
- 兼容版本列表的源头是根构建脚本中的 `jbgeCompatibleVersions`，当前为空。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
