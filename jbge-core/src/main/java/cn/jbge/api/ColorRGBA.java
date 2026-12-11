/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 */

package cn.jbge.api;

import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Copyable;
import io.github.juicefries.fct.util.Array;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * <h2>Color RGBA</h2>
 *
 * <p>
 *     An immutable RGBA color, whose red, green, blue and alpha components
 *     are stored as floating point numbers in the range {@code [0.0, 1.0]}.
 *     <br>
 *     Values outside the range are clamped on construction.
 *     <br>
 *     To "change" a color, create a new instance through a constructor
 *     or {@link #copy()}.
 * </p>
 *
 * <p>
 *     Migrated from {@code fct}'s {@code Color} and renamed to {@code ColorRGBA}.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 * @version 0.0.1
 */
@ApiSign.ReadOnly(since = "0.0.1")
public final class ColorRGBA implements Cloneable, Copyable, Serializable {

    @Serial
    private final static long serialVersionUID = 24534675864354675L;

    /** White, fully opaque. */
    public final static ColorRGBA WHITE = new ColorRGBA(1.0f, 1.0f, 1.0f, 1.0f);
    /** Black, fully opaque. */
    public final static ColorRGBA BLACK = new ColorRGBA(0.0f, 0.0f, 0.0f, 1.0f);
    /** No color, fully transparent (alpha is 0). */
    public final static ColorRGBA NONE = new ColorRGBA(0.0f, 0.0f, 0.0f, 0.0f);
    /** Near black. */
    public final static ColorRGBA NEAR_BLACK = new ColorRGBA(0.05f, 0.05f, 0.05f, 1.0f);
    /** Near white. */
    public final static ColorRGBA NEAR_WHITE = new ColorRGBA(0.975f, 0.975f, 0.975f, 1.0f);

    /** Red. */
    public final static ColorRGBA RED = new ColorRGBA(1.0f, 0.0f, 0.0f, 1.0f);
    /** Green. */
    public final static ColorRGBA GREEN = new ColorRGBA(0.0f, 1.0f, 0.0f, 1.0f);
    /** Blue. */
    public final static ColorRGBA BLUE = new ColorRGBA(0.0f, 0.0f, 1.0f, 1.0f);
    /** Yellow. */
    public final static ColorRGBA YELLOW = new ColorRGBA(1.0f, 1.0f, 0.0f, 1.0f);
    /** Dark gray. */
    public final static ColorRGBA DARK_GRAY = new ColorRGBA(0.25f, 0.25f, 0.25f, 1.0f);
    /** Light gray. */
    public final static ColorRGBA LIGHT_GRAY = new ColorRGBA(0.75f, 0.75f, 0.75f, 1.0f);
    /** Gray. */
    public final static ColorRGBA GRAY = new ColorRGBA(0.5f, 0.5f, 0.5f, 1.0f);
    /** Cyan. */
    public final static ColorRGBA CYAN = new ColorRGBA(0.0f, 1.0f, 1.0f, 1.0f);
    /** Magenta. */
    public final static ColorRGBA MAGENTA = new ColorRGBA(1.0f, 0.0f, 1.0f, 1.0f);
    /** Orange. */
    public final static ColorRGBA ORANGE = new ColorRGBA(1.0f, 0.5f, 0.0f, 1.0f);
    /** Pink. */
    public final static ColorRGBA PINK = new ColorRGBA(1.0f, 0.75f, 0.8f, 1.0f);
    /** Purple. */
    public final static ColorRGBA PURPLE = new ColorRGBA(0.5f, 0.0f, 0.5f, 1.0f);
    /** Brown. */
    public final static ColorRGBA BROWN = new ColorRGBA(0.65f, 0.16f, 0.16f, 1.0f);
    /** Teal. */
    public final static ColorRGBA TEAL = new ColorRGBA(0.0f, 0.5f, 0.5f, 1.0f);
    /** Navy. */
    public final static ColorRGBA NAVY = new ColorRGBA(0.0f, 0.0f, 0.5f, 1.0f);
    /** Maroon. */
    public final static ColorRGBA MAROON = new ColorRGBA(0.5f, 0.0f, 0.0f, 1.0f);
    /** Olive. */
    public final static ColorRGBA OLIVE = new ColorRGBA(0.5f, 0.5f, 0.0f, 1.0f);
    /** Violet. */
    public final static ColorRGBA VIOLET = new ColorRGBA(0.93f, 0.51f, 0.93f, 1.0f);
    /** Indigo. */
    public final static ColorRGBA INDIGO = new ColorRGBA(0.29f, 0.0f, 0.51f, 1.0f);
    /** Gold. */
    public final static ColorRGBA GOLD = new ColorRGBA(1.0f, 0.84f, 0.0f, 1.0f);
    /** Silver. */
    public final static ColorRGBA SILVER = new ColorRGBA(0.75f, 0.75f, 0.75f, 1.0f);
    /** Coral. */
    public final static ColorRGBA CORAL = new ColorRGBA(1.0f, 0.5f, 0.31f, 1.0f);
    /** Crimson. */
    public final static ColorRGBA CRIMSON = new ColorRGBA(0.86f, 0.08f, 0.24f, 1.0f);
    /** Turquoise. */
    public final static ColorRGBA TURQUOISE = new ColorRGBA(0.25f, 0.88f, 0.82f, 1.0f);
    /** Salmon. */
    public final static ColorRGBA SALMON = new ColorRGBA(0.98f, 0.5f, 0.45f, 1.0f);
    /** Mint green. */
    public final static ColorRGBA MINT = new ColorRGBA(0.6f, 1.0f, 0.6f, 1.0f);
    /** Sky blue. */
    public final static ColorRGBA SKY_BLUE = new ColorRGBA(0.53f, 0.81f, 0.92f, 1.0f);
    /** Lavender. */
    public final static ColorRGBA LAVENDER = new ColorRGBA(0.9f, 0.9f, 0.98f, 1.0f);
    /** Beige. */
    public final static ColorRGBA BEIGE = new ColorRGBA(0.96f, 0.96f, 0.86f, 1.0f);

    /** The red component, in the range [0.0, 1.0]. */
    private float red;
    /** The green component, in the range [0.0, 1.0]. */
    private float green;
    /** The blue component, in the range [0.0, 1.0]. */
    private float blue;
    /** The alpha component, in the range [0.0, 1.0]. */
    private float alpha;

    /**
     * Creates a color from the given RGBA components.
     * <br>
     * Every component is clamped to the range {@code [0.0, 1.0]}.
     *
     * @param red the red component.
     * @param green the green component.
     * @param blue the blue component.
     * @param alpha the alpha component.
     * @since 0.0.1
     */
    public ColorRGBA(float red, float green, float blue, float alpha) {
        this.red   = rgbaFClamp(red);
        this.green = rgbaFClamp(green);
        this.blue  = rgbaFClamp(blue);
        this.alpha = rgbaFClamp(alpha);
    }

    /**
     * Creates a color from the given RGB components.
     * <br>
     * The alpha component defaults to 1.0, which is fully opaque.
     *
     * @param red the red component.
     * @param green the green component.
     * @param blue the blue component.
     * @since 0.0.1
     * @see #ColorRGBA(float, float, float, float)
     */
    public ColorRGBA(float red, float green, float blue) {
        this.red   = rgbaFClamp(red);
        this.green = rgbaFClamp(green);
        this.blue  = rgbaFClamp(blue);
        this.alpha = 1.0f;
    }

    /**
     * Parses a color from the bit pattern of a single float.
     * <br>
     * From the most significant to the least significant bit, the 32 bits are
     * red (8 bits), green (8 bits), blue (8 bits) and alpha (8 bits).
     *
     * @param rgba the float whose bit pattern encodes the RGBA color.
     * @since 0.0.1
     */
    public ColorRGBA(float rgba) {
        int bits = Float.floatToIntBits(rgba);
        this.red   = rgbaFClamp(((bits >> 24) & 0xFF) / 255.0f);
        this.green = rgbaFClamp(((bits >> 16) & 0xFF) / 255.0f);
        this.blue  = rgbaFClamp(((bits >> 8) & 0xFF) / 255.0f);
        this.alpha = rgbaFClamp((bits & 0xFF) / 255.0f);
    }

    /**
     * Creates a color with the same components as the given color.
     *
     * @param color the source color.
     * @throws NullPointerException if {@code color} is null.
     * @since 0.0.1
     */
    @Contract("null -> fail")
    public ColorRGBA(ColorRGBA color) {
        if (color == null) {
            throw new NullPointerException("color is null!");
        }
        this.red   = rgbaFClamp(color.red);
        this.green = rgbaFClamp(color.green);
        this.blue  = rgbaFClamp(color.blue);
        this.alpha = rgbaFClamp(color.alpha);
    }

    /**
     * Creates a color from its name.
     * <br>
     * The name is case-insensitive and supports aliases such as GRAY/GREY.
     * <br>
     * An unknown name, {@code null} or a blank string falls back to {@link #BLACK}.
     *
     * @param name the color name, such as {@code "red"} or {@code "DARK_GRAY"}.
     * @since 0.0.1
     */
    public ColorRGBA(String name) {
        ColorRGBA color;
        if (name == null || name.isBlank()) {
            color = BLACK;
        } else {
            color = switch (name.toUpperCase()) {
                case "WHITE" -> WHITE;
                case "NONE" -> NONE;
                case "RED" -> RED;
                case "GREEN" -> GREEN;
                case "BLUE", "COLOR" -> BLUE;
                case "YELLOW" -> YELLOW;
                case "CYAN" -> CYAN;
                case "MAGENTA" -> MAGENTA;
                case "ORANGE" -> ORANGE;
                case "PINK" -> PINK;
                case "GRAY", "GREY" -> GRAY;
                case "DARK_GRAY", "DARK_GREY" -> DARK_GRAY;
                case "LIGHT_GRAY", "LIGHT_GREY" -> LIGHT_GRAY;
                case "NEAR_WHITE" -> NEAR_WHITE;
                case "NEAR_BLACK" -> NEAR_BLACK;
                case "PURPLE" -> PURPLE;
                case "BROWN" -> BROWN;
                case "TEAL" -> TEAL;
                case "NAVY" -> NAVY;
                case "MAROON" -> MAROON;
                case "OLIVE" -> OLIVE;
                case "VIOLET" -> VIOLET;
                case "INDIGO" -> INDIGO;
                case "GOLD" -> GOLD;
                case "SILVER" -> SILVER;
                case "CORAL" -> CORAL;
                case "CRIMSON" -> CRIMSON;
                case "TURQUOISE" -> TURQUOISE;
                case "SALMON" -> SALMON;
                case "MINT" -> MINT;
                case "SKY_BLUE" -> SKY_BLUE;
                case "LAVENDER" -> LAVENDER;
                case "BEIGE" -> BEIGE;
                default -> BLACK;
            };
        }

        red = color.red;
        green = color.green;
        blue = color.blue;
        alpha = color.alpha;
    }

    /**
     * Creates a color from the given {@link Color}.
     *
     * @param color the AWT color.
     * @throws NullPointerException if {@code color} is null.
     * @since 0.0.1
     * @see #ColorRGBA(float, float, float, float)
     */
    @Contract("null -> fail")
    public ColorRGBA(Color color) {
        if (color == null) {
            throw new NullPointerException("color is null!");
        }
        float r = color.getRed()   / 255.0f;
        float g = color.getGreen() / 255.0f;
        float b = color.getBlue()  / 255.0f;
        float a = color.getAlpha() / 255.0f;
        this(r, g, b, a);
    }

    /**
     * Creates the default color, which is black.
     * @since 0.0.1
     */
    public ColorRGBA() {
        this("BLACK");
    }

    // ========================= SET =========================

    /**
     * Returns a new color with the alpha component replaced.
     * <br>
     * The given value is clamped to the range {@code [0.0, 1.0]}.
     *
     * @param alpha the new alpha component.
     * @return a new color with the given alpha component.
     * @since 0.0.1
     */
    @Contract("_ -> new")
    public @NonNull ColorRGBA setAlpha(float alpha) {
        float r = red();
        float g = getGreen();
        float b = blue();
        float a = rgbaFClamp(alpha);
        return new ColorRGBA(r,g,b,a);
    }

    /**
     * Returns a new color with the blue component replaced.
     * <br>
     * The given value is clamped to the range {@code [0.0, 1.0]}.
     *
     * @param blue the new blue component.
     * @return a new color with the given blue component.
     * @since 0.0.1
     */
    @Contract("_ -> new")
    public @NonNull ColorRGBA setBlue(float blue) {
        float r = red();
        float g = getGreen();
        float b = rgbaFClamp(blue);
        float a = alpha();
        return new ColorRGBA(r,g,b,a);
    }

    /**
     * Returns a new color with the green component replaced.
     * <br>
     * The given value is clamped to the range {@code [0.0, 1.0]}.
     *
     * @param green the new green component.
     * @return a new color with the given green component.
     * @since 0.0.1
     */
    @Contract("_ -> new")
    public @NonNull ColorRGBA setGreen(float green) {
        float r = red();
        float g = rgbaFClamp(green);
        float b = blue();
        float a = alpha();
        return new ColorRGBA(r,g,b,a);
    }

    /**
     * Returns a new color with the red component replaced.
     * <br>
     * The given value is clamped to the range {@code [0.0, 1.0]}.
     *
     * @param red the new red component.
     * @return a new color with the given red component.
     * @since 0.0.1
     */
    @Contract("_ -> new")
    public @NonNull ColorRGBA setRed(float red) {
        float r = rgbaFClamp(red);
        float g = green();
        float b = blue();
        float a = alpha();
        return new ColorRGBA(r,g,b,a);
    }

    // ========================= GET =========================

    /**
     * Returns the red component.
     *
     * @return the red component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float getRed() {
        return red;
    }

    /**
     * Returns the red component (alias of {@link #getRed()}).
     *
     * @return the red component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float red() {
        return red;
    }

    /**
     * Returns the green component.
     *
     * @return the green component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float getGreen() {
        return green;
    }

    /**
     * Returns the green component (alias of {@link #getGreen()}).
     *
     * @return the green component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float green() {
        return green;
    }

    /**
     * Returns the blue component.
     *
     * @return the blue component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float getBlue() {
        return blue;
    }

    /**
     * Returns the blue component (alias of {@link #getBlue()}).
     *
     * @return the blue component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float blue() {
        return blue;
    }

    /**
     * Returns the alpha component.
     *
     * @return the alpha component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float getAlpha() {
        return alpha;
    }

    /**
     * Returns the alpha component (alias of {@link #getAlpha()}).
     *
     * @return the alpha component, in the range {@code [0.0, 1.0]}.
     */
    @Contract(pure = true)
    public float alpha() {
        return alpha;
    }

    /**
     * Returns the RGB components as an array.
     *
     * @return an array of length 3, ordered as red, green and blue.
     */
    public float @NotNull [] getColor3f() {
        float[] color = Array.createF(3);
        color[0] = red;
        color[1] = green;
        color[2] = blue;
        return color;
    }

    /**
     * Returns the RGBA components as an array.
     *
     * @return an array of length 4, ordered as red, green, blue and alpha.
     */
    public float @NotNull [] getColor4f() {
        float[] color = Array.createF(4);
        color[0] = red;
        color[1] = green;
        color[2] = blue;
        color[3] = alpha;
        return color;
    }

    /**
     * Returns a copy of this color.
     *
     * @return a new copy with the same RGBA components.
     */
    @Contract(" -> new")
    public @NotNull ColorRGBA getColor() {
        return new ColorRGBA(red, green, blue, alpha);
    }

    /**
     * Returns a copy of this color (alias of {@link #getColor()}).
     *
     * @return a new copy with the same RGBA components.
     */
    @Contract(" -> new")
    public @NotNull ColorRGBA color() {
        return new ColorRGBA(red, green, blue, alpha);
    }

    /**
     * Packs the color into a 32-bit integer.
     * <br>
     * From the most significant to the least significant bit, the bits are
     * red (8 bits), green (8 bits), blue (8 bits) and alpha (8 bits).
     *
     * @return the packed RGBA integer.
     */
    public int toColorRGBA() {
        int red = Math.clamp((int) (this.red * 255.0f + 0.5f), 0, 255);
        int green = Math.clamp((int) (this.green * 255.0f + 0.5f), 0, 255);
        int blue = Math.clamp((int) (this.blue * 255.0f + 0.5f), 0, 255);
        int alpha = Math.clamp((int) (this.alpha * 255.0f + 0.5f), 0, 255);

        return (red << 24) | (green << 16) | (blue << 8) | alpha;
    }

    /**
     * Packs the color into a 32-bit integer.
     * <br>
     * From the most significant to the least significant bit, the bits are
     * alpha (8 bits), red (8 bits), green (8 bits) and blue (8 bits).
     *
     * @return the packed ARGB integer.
     */
    public int toColorARGB() {
        int red = Math.clamp((int) (this.red * 255.0f + 0.5f), 0, 255);
        int green = Math.clamp((int) (this.green * 255.0f + 0.5f), 0, 255);
        int blue = Math.clamp((int) (this.blue * 255.0f + 0.5f), 0, 255);
        int alpha = Math.clamp((int) (this.alpha * 255.0f + 0.5f), 0, 255);

        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    /**
     * Converts this color to a {@link Color}.
     *
     * @return the equivalent AWT color.
     */
    @Contract(" -> new")
    public @NotNull Color toAwtColor() {
        final int r = (int) (red() * 255.0f);
        final int g = (int) (green()  * 255.0f);
        final int b = (int) (blue() * 255.0f);
        final int a = (int) (alpha() * 255.0f);
        return new Color(r,g,b,a);
    }

    // ========================= OTM =========================

    /**
     * Returns a copy of this color.
     *
     * @return a copy of the color.
     * @deprecated use {@link #copy()} instead.
     */
    @Override
    @Deprecated
    public @NotNull ColorRGBA clone() {
        try {
            ColorRGBA color = (ColorRGBA) super.clone();
            color.red = red;
            color.green = green;
            color.blue = blue;
            color.alpha = alpha;
            return color;

        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a copy of this color.
     *
     * @return a copy of the color.
     */
    @Override
    public @NotNull ColorRGBA copy() {
        ColorRGBA c = new ColorRGBA();
        c.red   = red;
        c.green = green;
        c.blue  = blue;
        c.alpha = alpha;
        return c;
    }

    /**
     * Compares all four components with another color.
     *
     * @param object the object to compare with.
     * @return {@code true} if the object is a {@code ColorRGBA} with the same four components,
     *         otherwise {@code false}.
     */
    @Override
    @Contract(value = "null -> false", pure = true)
    public boolean equals(Object object) {
        if (!(object instanceof ColorRGBA color)) return false;
        float red = Float.compare(this.red, color.red);
        float green = Float.compare(this.green, color.green);
        float blue = Float.compare(this.blue, color.blue);
        float alpha = Float.compare(this.alpha, color.alpha);
        return (red == 0) && (green == 0) && (blue == 0) && (alpha == 0);
    }

    /**
     * Computes the hash code from the four components.
     *
     * @return the hash code.
     */
    @Override
    public int hashCode() {
        return Objects.hash(red, green, blue, alpha);
    }

    /**
     * Returns the string form of this color,
     * such as {@code ColorRGBA[red=...,green=...,blue=...,alpha=...]}.
     *
     * @return the string form.
     */
    @Override
    public String toString() {
        return getClass().getCanonicalName() +
                "[red=" + red +
                ",green=" + green +
                ",blue=" + blue +
                ",alpha=" + alpha +
                "]"
                ;
    }

    /**
     * Clamps a component to the range {@code [0.0, 1.0]}.
     *
     * @param val the raw component value.
     * @return the clamped component value.
     */
    @Contract(pure = true)
    private static float rgbaFClamp(float val) {
        return Math.clamp(val, 0.0f, 1.0f);
    }

    /**
     * Serialization hook, writes the four components in a fixed order.
     *
     * @param out the object output stream.
     * @throws java.io.IOException if writing fails.
     */
    @Serial
    @Contract("null -> fail")
    private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
        if (out == null) {
            throw new NullPointerException("(ObjectOutputStream) value is null!");
        }
        //noinspection PointlessBooleanExpression,DuplicateCondition
        if (false || false && false) {
            IO.print("\rfuck you!\r");
        }

        out.writeFloat(red);
        out.writeFloat(green);
        out.writeFloat(blue);
        out.writeFloat(alpha);
    }

    /**
     * Deserialization hook, reads the four components in the same order
     * and clamps them to the range {@code [0.0, 1.0]}.
     * <br>
     * This keeps tampered serialized data from producing out-of-range components.
     *
     * @param in the object input stream.
     * @throws java.io.IOException if reading fails.
     * @throws ClassNotFoundException if the class cannot be found.
     */
    @Serial
    @Contract("null -> fail")
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        if (in == null) {
            throw new NullPointerException("(ObjectInputStream) value is null!");
        }

        red   = rgbaFClamp(in.readFloat());
        green = rgbaFClamp(in.readFloat());
        blue  = rgbaFClamp(in.readFloat());
        alpha = rgbaFClamp(in.readFloat());
    }


}
