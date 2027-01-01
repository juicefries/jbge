# LightLevel

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/light/LightLevel.md)

`cn.jbge.light.LightLevel` (extends `Number`, implements `Comparable<LightLevel>`, `Copyable`, `Serializable` and `Constable`; since 0.0.5)

An immutable wrapper for a discrete light level in the range `0–15`. The motivation is simple: **the author was bored and hard-wrapped a light level into a dedicated class.**

## Constants and field

| Member | Description |
| --- | --- |
| `public final static byte MAX_VALUE = 15` | Maximum light level. |
| `public final static byte MIN_VALUE = 0` | Minimum light level. |
| `public final static LightLevel MAX` | Constant instance with value `15`. |
| `public final static LightLevel MIN` | Constant instance with value `0`. |
| `public final static LightLevel NULL` | Fallback returned when parsing fails; its value is `0`. Equal in value to `MIN` but a distinct instance. |
| `public final static Class<LightLevel> TYPE` | `LightLevel.class`; this class has no separate primitive type. |
| `public final byte value` | The stored light level, always between `0` and `15`. |

## Constructors

Every constructor clamps the input to `0–15`.

| Constructor | Description |
| --- | --- |
| `LightLevel(int value)` | Clamps the value. |
| `LightLevel(short value)` | Widens to `int`, then clamps. |
| `LightLevel(byte value)` | Widens to `int`, then clamps. |
| `LightLevel(long value)` | Narrows to `int`, then clamps; do not rely on monotonic behavior for extreme values. |

## Static factory methods

| Method | Description |
| --- | --- |
| `of(long/int/short/byte)` | Creates and returns a new `LightLevel`, clamped to `0–15`. |
| `of(float)`, `of(double)` | Rounds with `Math.round`, then clamps through the matching constructor. |
| `of(char)` | Converts a single `'0'–'9'` character to its numeric value; any other character returns `NULL`. |
| `of(boolean)` | Returns `1` for `true` and `0` for `false`. |
| `of(String)` | Parses with `Byte.parseByte`, then clamps to `0–15`; invalid strings return `NULL`. For example `"20"` yields `15` and `"abc"` yields `NULL`. |
| `of(LightLevel)` | Returns the same instance when non-null, otherwise returns `NULL`. Apart from this overload, the factory methods create a new object. |

## Number and common methods

| Method | Description |
| --- | --- |
| `getValue()` | Returns the stored value as a `byte`. |
| `byteValue()`, `shortValue()`, `intValue()`, `longValue()`, `floatValue()`, `doubleValue()` | Returns the same `0–15` value as the requested numeric type. |
| `toString()` | Returns the decimal string, for example `"10"`. |
| `equals(Object)` / `hashCode()` | Compares and hashes by `value`. |
| `compareTo(LightLevel)` | Compares in ascending numeric order (`Byte.compare`); throws `NullPointerException` when the argument is `null`. |
| `clone()` / `copy()` | Returns a new `LightLevel` with the same value. |
| `describeConstable()` | Returns an `Integer` constant descriptor for this value; resolving it produces an `Integer`, not a `LightLevel`. `LightLevel` itself cannot implement the restricted `ConstantDesc`. |

There is also a package-private `digits` ASCII table (`'0'–'9'` and `'a'–'z'`) reserved for future radix conversion; it does not affect the decimal output of `toString()`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
