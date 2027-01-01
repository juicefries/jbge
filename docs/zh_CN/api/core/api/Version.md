# Version

若需要英文版请见 [English](/docs/en_US/api/core/api/Version.md)

`cn.jbge.api.Version`

JBGE 版本信息的只读入口。实现 `Uninitialized`，不可实例化。

## 字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `public final static String VERSION` | `String` | 当前构建的 JBGE 版本，由 `@BuildTimeFill(Fields.VERSION)` 在构建时填入；当前为 `"0.0.5"`。 |

## 方法

```java
public static String[] getCompatibleVersion();
```

返回当前 JBGE 声明的额外兼容版本列表。返回值是内部数组的副本，修改它不会影响后续调用。列表来自构建期填充的 `compatibles` 字段，当前默认构建为空列表。

## 构建时填充

```java
@BuildTimeFill(Fields.VERSION)
public final static String VERSION = "";

@BuildTimeFill(Fields.COMPATIBLES)
private final static String[] compatibles = {};
```

- `VERSION` 接收根构建脚本中的项目版本。
- `compatibles` 接收根构建脚本中的 `jbgeCompatibleVersions` 列表，它同时用于模组清单中 `${compatibles}` 的替换。
- 两者都通过 [BuildTimeFill](BuildTimeFill.md) 在构建期填充，详见 [Fields](Fields.md)。

## 版本兼容用途

默认加载器检查 `depends.jbge` 时，会结合 `VERSION` 与 `getCompatibleVersion()`：模组声明的 `version` 等于当前 JBGE 版本，或当前版本出现在模组的 `compatible_version` 中，或模组声明的 `version` 出现在本类的兼容列表中，均视为兼容。具体规则见[模组依赖](../../mod/ModuleDependency.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
