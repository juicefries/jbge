# MathUtil

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/util/MathUtil.md)

`cn.jbge.util.MathUtil`

Math helpers; currently only an integer-multiple check.

## Method

| Method | Description |
| --- | --- |
| `static boolean match(long unit, long val)` | Whether `val` is an integer multiple of `unit`; zero and negative multiples return `true`. `unit <= 0` throws `IllegalArgumentException`. |

```java
MathUtil.match(16, 32);   // true
MathUtil.match(16, 0);    // true
MathUtil.match(16, -16);  // true
MathUtil.match(16, 17);   // false
```

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
