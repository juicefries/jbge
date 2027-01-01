# EnvironmentType

若需要英文版请见 [English](/docs/en_US/api/core/api/EnvironmentType.md)

`cn.jbge.api.EnvironmentType`

表示模组或加载器所处环境的枚举，用于清单的 `environment` 字段、加载器宿主类型和入口阶段判断。

## 枚举常量

| 常量 | `getNames()` 返回的名称 | 含义 |
| --- | --- | --- |
| `All` | `all`、`All`、`ALL`、`*` | 不限制环境；模组可被任意宿主加载。 |
| `Client` | `client`、`Client`、`CLIENT` | 物理客户端。 |
| `Server` | `server`、`Server`、`SERVER` | 物理服务端（专用服务端）。 |

清单里推荐写 `*`、`client`、`server`；其余名称是对应的别名。

## 方法

```java
public String[] getNames();
public boolean match(String string);
public static EnvironmentType of(String type);
public static EnvironmentType of(EnvironmentType type);
```

- `getNames()`：返回名称数组的副本，修改返回值不会影响枚举常量。
- `match(String string)`：精确匹配该常量的任一名称；传入 `null` 返回 `false`，未匹配返回 `false`。
- `of(String type)`：按 `All`、`Client`、`Server` 的顺序匹配名称，返回对应常量；`type` 为 `null` 抛 `NullPointerException`，不匹配任何名称抛 `IllegalArgumentException("No matching type found!")`。名称匹配区分大小写，必须使用上表中的写法。
- `of(EnvironmentType type)`：`null` 返回 `All`，否则原样返回传入的枚举常量。

加载器不允许宿主环境为 `All`；`DesktopModLoader(EnvironmentType)` 会拒绝 `All`，只接受 `Client` 或 `Server`。默认加载器解析清单的 `environment` 时使用 `EnvironmentType.of(String)`，缺省为 `All`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
