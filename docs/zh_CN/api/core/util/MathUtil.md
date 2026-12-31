# MathUtil

若需要英文版请见 [English](/docs/en_US/api/core/util/MathUtil.md)

`cn.jbge.util.MathUtil`

数学辅助方法，目前只包含整数倍判断。

## 方法

| 方法 | 说明 |
| --- | --- |
| `static boolean match(long unit, long val)` | 判断 `val` 是否为 `unit` 的整数倍，零和负整数倍也返回 `true`。`unit <= 0` 抛 `IllegalArgumentException`。 |

```java
MathUtil.match(16, 32);   // true
MathUtil.match(16, 0);    // true
MathUtil.match(16, -16);  // true
MathUtil.match(16, 17);   // false
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
