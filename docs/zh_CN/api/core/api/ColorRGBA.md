# ColorRGBA

若需要英文版请见 [English](/docs/en_US/api/core/api/ColorRGBA.md)

`cn.jbge.api.ColorRGBA`

不可变的 RGBA 颜色，四个分量都是 `[0.0, 1.0]` 范围内的 `float`。构造时越界分量会被钳制到该范围。

## 构造

| 构造器 | 说明 |
| --- | --- |
| `ColorRGBA(float red, float green, float blue, float alpha)` | 用四个分量创建。 |
| `ColorRGBA(float red, float green, float blue)` | alpha 为 `1.0`（不透明）。 |
| `ColorRGBA(float rgba)` | 按 `float` 的 32 位位模式，从高位到低位依次取 R、G、B、A，各 8 位。 |
| `ColorRGBA(ColorRGBA color)` | 复制已有颜色；`null` 抛 `NullPointerException`。 |
| `ColorRGBA(java.awt.Color color)` | 从 AWT 颜色转换；`null` 抛 `NullPointerException`。 |
| `ColorRGBA(String name)` | 按颜色名创建，不区分大小写；支持常量名及 `GREY`、`DARK_GREY`、`LIGHT_GREY`、`COLOR`（等值于 `BLUE`）；`null`、空白或未知名称得到 `BLACK`。 |
| `ColorRGBA()` | 黑色，等价于 `BLACK`。 |

## 常量

`WHITE`、`BLACK`、`NONE`（透明）、`NEAR_BLACK`、`NEAR_WHITE`、`RED`、`GREEN`、`BLUE`、`YELLOW`、`DARK_GRAY`、`LIGHT_GRAY`、`GRAY`、`CYAN`、`MAGENTA`、`ORANGE`、`PINK`、`PURPLE`、`BROWN`、`TEAL`、`NAVY`、`MAROON`、`OLIVE`、`VIOLET`、`INDIGO`、`GOLD`、`SILVER`、`CORAL`、`CRIMSON`、`TURQUOISE`、`SALMON`、`MINT`、`SKY_BLUE`、`LAVENDER`、`BEIGE`。

除 `NONE` 外，常量 alpha 均为 `1.0`。

## 读取与转换

| 方法 | 说明 |
| --- | --- |
| `getRed()` / `red()`、`getGreen()` / `green()`、`getBlue()` / `blue()`、`getAlpha()` / `alpha()` | 读取各分量。 |
| `getColor3f()`、`getColor4f()` | 返回新数组，依次为 R、G、B（A）。 |
| `getColor()` / `color()` / `copy()` | 返回一个副本。 |
| `toColorRGBA()` | 打包为 `int`，从高位到低位为 R、G、B、A，各 8 位。 |
| `toColorARGB()` | 打包为 `int`，从高位到低位为 A、R、G、B，各 8 位。 |
| `toAwtColor()` | 转为 `java.awt.Color`。 |

## 修改

`setRed(float)`、`setGreen(float)`、`setBlue(float)`、`setAlpha(float)` 返回替换了对应分量的**新实例**，传入值会被钳制；原实例不变。

## 其他

`equals` 比较四个分量，`hashCode` 基于四个分量，`toString` 输出各分量值。`clone()` 已标记弃用，改用 `copy()`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
