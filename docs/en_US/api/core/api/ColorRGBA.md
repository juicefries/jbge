# ColorRGBA

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/ColorRGBA.md)

`cn.jbge.api.ColorRGBA`

An immutable RGBA color whose four components are `float` values in `[0.0, 1.0]`. Out-of-range components are clamped during construction.

## Constructors

| Constructor | Description |
| --- | --- |
| `ColorRGBA(float red, float green, float blue, float alpha)` | Creates a color from four components. |
| `ColorRGBA(float red, float green, float blue)` | Alpha is `1.0` (opaque). |
| `ColorRGBA(float rgba)` | Reads R, G, B and A from the 32-bit `float` bit pattern, high to low, 8 bits each. |
| `ColorRGBA(ColorRGBA color)` | Copies an existing color; `null` throws `NullPointerException`. |
| `ColorRGBA(java.awt.Color color)` | Converts from an AWT color; `null` throws `NullPointerException`. |
| `ColorRGBA(String name)` | Creates from a color name, case-insensitive. Supports constant names and aliases `GREY`, `DARK_GREY`, `LIGHT_GREY`, and `COLOR` (same as `BLUE`). `null`, blank or unknown names produce `BLACK`. |
| `ColorRGBA()` | Black, equivalent to `BLACK`. |

## Constants

`WHITE`, `BLACK`, `NONE` (transparent), `NEAR_BLACK`, `NEAR_WHITE`, `RED`, `GREEN`, `BLUE`, `YELLOW`, `DARK_GRAY`, `LIGHT_GRAY`, `GRAY`, `CYAN`, `MAGENTA`, `ORANGE`, `PINK`, `PURPLE`, `BROWN`, `TEAL`, `NAVY`, `MAROON`, `OLIVE`, `VIOLET`, `INDIGO`, `GOLD`, `SILVER`, `CORAL`, `CRIMSON`, `TURQUOISE`, `SALMON`, `MINT`, `SKY_BLUE`, `LAVENDER`, `BEIGE`.

All constants have alpha `1.0` except `NONE`.

## Reading and conversion

| Method | Description |
| --- | --- |
| `getRed()` / `red()`, `getGreen()` / `green()`, `getBlue()` / `blue()`, `getAlpha()` / `alpha()` | Read a component. |
| `getColor3f()`, `getColor4f()` | Return new arrays containing R, G, B (and A). |
| `getColor()` / `color()` / `copy()` | Return a copy. |
| `toColorRGBA()` | Packs into an `int`: R, G, B, A from high to low, 8 bits each. |
| `toColorARGB()` | Packs into an `int`: A, R, G, B from high to low, 8 bits each. |
| `toAwtColor()` | Converts to `java.awt.Color`. |

## Modification

`setRed(float)`, `setGreen(float)`, `setBlue(float)` and `setAlpha(float)` return a **new** instance with the component replaced; the input is clamped and the original instance is unchanged.

## Other

`equals` compares the four components, `hashCode` is based on them, and `toString` outputs them. `clone()` is deprecated; use `copy()`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
