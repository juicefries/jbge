# Invoke

若需要英文版请见 [English](/docs/en_US/api/core/api/Invoke.md)

`cn.jbge.api.Invoke`（函数式接口）

可登记的无参数调用项。核心通过 `Registries.INVOKE` 保存它们，调用方可以按键查找后执行。

```java
void onInvoke();
```

## 静态方法

| 方法 | 说明 |
| --- | --- |
| `Invoke.register(Identifier identifier, Invoke invoke)` | 登记到 `Registries.INVOKE`；返回实际登记的值。任一参数为 `null` 抛 `NullPointerException`；重复标识符抛 `IllegalStateException`。 |
| `Invoke.get(Identifier identifier)` | 按标识符查询，不存在返回 `null`；`identifier` 为 `null` 抛 `NullPointerException`。 |

查找结果由调用方自行决定如何执行，接口不提供统一的调用调度。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
