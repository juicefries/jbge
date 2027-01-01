# LightLevel

若需要英文版请见 [English](/docs/en_US/api/core/light/LightLevel.md)

`cn.jbge.light.LightLevel`（继承 `Number`，实现 `Comparable<LightLevel>`、`Copyable`、`Serializable`、`Constable`，自 0.0.5 起）

一个不可变的光照等级值封装，保存范围 `0–15` 的离散光照值。类文档里的动机也很简单：**作者闲得没事儿，把光照等级硬封装成了一个类**。

## 常量与字段

| 成员 | 说明 |
| --- | --- |
| `public final static byte MAX_VALUE = 15` | 最大光照等级。 |
| `public final static byte MIN_VALUE = 0` | 最小光照等级。 |
| `public final static LightLevel MAX` | 值为 `15` 的常量实例。 |
| `public final static LightLevel MIN` | 值为 `0` 的常量实例。 |
| `public final static LightLevel NULL` | 解析失败时使用的回退值，数值为 `0`；与 `MIN` 数值相等但是不同实例。 |
| `public final static Class<LightLevel> TYPE` | `LightLevel.class`；本类没有单独的基本类型。 |
| `public final byte value` | 实际存储的光照等级，始终在 `0–15` 之间。 |

## 构造器

所有构造器都会把输入夹到 `0–15`：

| 构造器 | 说明 |
| --- | --- |
| `LightLevel(int value)` | 直接夹取。 |
| `LightLevel(short value)` | 转成 `int` 后夹取。 |
| `LightLevel(byte value)` | 转成 `int` 后夹取。 |
| `LightLevel(long value)` | 先窄化成 `int`，再夹取；极端大小时不要依赖其单调性。 |

## 静态工厂方法

| 方法 | 说明 |
| --- | --- |
| `of(long/int/short/byte)` | 创建并返回新的 `LightLevel`，范围夹到 `0–15`。 |
| `of(float)`、`of(double)` | 先按 `Math.round` 取整，再交给对应构造器夹取。 |
| `of(char)` | 单个字符 `'0'–'9'` 转成对应数字；其他字符返回 `NULL`。 |
| `of(boolean)` | `true` 返回 `1`，`false` 返回 `0`。 |
| `of(String)` | 先按 `Byte.parseByte` 解析，再夹到 `0–15`；无法解析时返回 `NULL`。例如 `"20"` 得到 `15`，`"abc"` 得到 `NULL`。 |
| `of(LightLevel)` | 参数非空时直接返回同一个实例，为 `null` 时返回 `NULL`。除这个重载外，其他 `of` 都创建新对象。 |

## Number 与常用方法

| 方法 | 说明 |
| --- | --- |
| `getValue()` | 返回 `byte` 类型的存储值。 |
| `byteValue()`、`shortValue()`、`intValue()`、`longValue()`、`floatValue()`、`doubleValue()` | 以对应数值类型返回同一个 `0–15` 的值。 |
| `toString()` | 返回十进制字符串，例如 `"10"`。 |
| `equals(Object)` / `hashCode()` | 按 `value` 判断相等并计算哈希。 |
| `compareTo(LightLevel)` | 按数值升序比较（`Byte.compare`）；参数为 `null` 时抛 `NullPointerException`。 |
| `clone()` / `copy()` | 返回相同数值的新 `LightLevel` 实例。 |
| `describeConstable()` | 返回值为该光照等级的 `Integer` 常量描述符；解析结果是 `Integer` 而不是 `LightLevel`。`LightLevel` 本身不能实现受限制的 `ConstantDesc`。 |

内部还有一个包内可见的 `digits` 字符表（`'0'–'9'` 与 `'a'–'z'` 的 ASCII 码），用于将来的进制转换，目前不影响 `toString()` 的十进制输出。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
