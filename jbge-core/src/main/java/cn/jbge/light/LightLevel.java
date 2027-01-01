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

package cn.jbge.light;

import io.github.juicefries.fct.sign.Copyable;
import java.io.Serial;
import java.io.Serializable;
import java.lang.constant.Constable;
import java.lang.constant.ConstantDesc;
import java.util.Objects;
import java.util.Optional;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * <h2>LightLevel</h2>
 *
 * <p>
 *     A small immutable wrapper for a light level in the range
 *     {@link #MIN_VALUE} through {@link #MAX_VALUE} (0–15), matching the
 *     discrete light levels used by Minecraft-style light propagation.
 *     <br>
 *     The value is stored in a single {@code byte}; constructor and factory
 *     arguments are clamped into the valid range. Instances are comparable by
 *     value, serializable, copyable, and expose static factory methods for
 *     common primitive and string inputs.
 *     <br>
 *     The author added this class simply because they were bored and wanted to
 *     hard-wrap a light level into a dedicated type.
 *     <br>
 *     This type of document is written by AI.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @see Number
 * @see Comparable
 * @see Constable
 */
public final class LightLevel extends Number implements Comparable<LightLevel>,Copyable, Serializable, Constable {

    @Serial
    private final static long serialVersionUID = 120L;

    /**
     * The maximum light level, {@code 15}.
     * @since 0.0.5
     */
    public final static byte MAX_VALUE = 15;

    /**
     * The minimum light level, {@code 0}.
     * @since 0.0.5
     */
    public final static byte MIN_VALUE = 0;

    /**
     * A light level with the maximum value, {@code 15}.
     * @since 0.0.5
     */
    @SuppressWarnings("unused")
    public final static LightLevel MAX = new LightLevel(MAX_VALUE);

    /**
     * A light level with the minimum value, {@code 0}.
     * @since 0.0.5
     */
    @SuppressWarnings("unused")
    public final static LightLevel MIN = new LightLevel(MIN_VALUE);

    /**
     * The fallback light level, {@code 0}. It is returned by factory methods
     * when their input cannot be parsed. It has the same numeric value as
     * {@link #MIN} but is a separate constant instance.
     * @since 0.0.5
     */
    public final static LightLevel NULL = new LightLevel(MIN_VALUE);

    /**
     * The runtime class object of {@link LightLevel}. Since this class has no
     * separate primitive type, this is {@code LightLevel.class}.
     * @since 0.0.5
     */
    @SuppressWarnings("unused")
    public final static Class<LightLevel> TYPE = LightLevel.class;

    /**
     * ASCII digit table for radix conversion: {@code '0'–'9'} followed by
     * {@code 'a'–'z'}. This is an internal table matching the one in
     * {@link Integer}.
     */
    @SuppressWarnings("unused")
    static final byte[] digits = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
            'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
            'u', 'v', 'w', 'x', 'y', 'z'
    };

    /**
     * The stored light level, always in the range {@code 0–15}.
     * @since 0.0.5
     */
    public final byte value;

    /**
     * Creates a light level from an {@code int}, clamping it to
     * {@link #MIN_VALUE}–{@link #MAX_VALUE}.
     *
     * @param value the requested light level
     * @since 0.0.5
     */
    public LightLevel(int value) {
        this.value = (byte) Math.clamp(value,MIN_VALUE,MAX_VALUE);
    }

    /**
     * Creates a light level from a {@code short}, clamping it to
     * {@link #MIN_VALUE}–{@link #MAX_VALUE}.
     *
     * @param value the requested light level
     * @since 0.0.5
     */
    public LightLevel(short value) {
        this((int) value);
    }

    /**
     * Creates a light level from a {@code byte}, clamping it to
     * {@link #MIN_VALUE}–{@link #MAX_VALUE}.
     *
     * @param value the requested light level
     * @since 0.0.5
     */
    public LightLevel(byte value) {
        this((int) value);
    }

    /**
     * Creates a light level from a {@code long}. The value is narrowed to
     * {@code int} and then clamped to {@link #MIN_VALUE}–{@link #MAX_VALUE}.
     *
     * @param value the requested light level
     * @since 0.0.5
     */
    public LightLevel(long value) {
        this((int) value);
    }

    /**
     * <h2>of</h2>
     *
     * <p>
     *     Creates a new light level from a {@code long} value, narrowed to
     *     {@code int} and clamped to the valid range.
     * </p>
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(long value) {
        return new LightLevel(value);
    }

    /**
     * Creates a new light level from an {@code int}, clamped to the valid range.
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(int value) {
        return new LightLevel(value);
    }

    /**
     * Creates a new light level from a {@code short}, clamped to the valid range.
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(short value) {
        return new LightLevel(value);
    }

    /**
     * Creates a new light level from a {@code byte}, clamped to the valid range.
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(byte value) {
        return new LightLevel(value);
    }

    /**
     * Creates a new light level by rounding a {@code float} with
     * {@link Math#round(float)} and passing the result through the
     * {@link #LightLevel(int)} constructor.
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(float value) {
        return new LightLevel(Math.round(value));
    }

    /**
     * Creates a new light level by rounding a {@code double} with
     * {@link Math#round(double)} and passing the result through the
     * {@link #LightLevel(long)} constructor.
     *
     * @param value the requested light level
     * @return a new light level in the range 0–15
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(double value) {
        return new LightLevel(Math.round(value));
    }

    /**
     * Converts a single digit character in the range {@code '0'–'9'} to its
     * numeric light level. Any other character returns {@link #NULL}.
     *
     * @param value the character to parse
     * @return a new light level for {@code '0'}–{@code '9'}, or {@link #NULL}
     * @since 0.0.5
     */
    public static LightLevel of(char value) {
        try {
            return of(Byte.parseByte(String.valueOf(value)));
        } catch (NumberFormatException e) {
            return NULL;
        }
    }

    /**
     * Converts a boolean to a light level: {@code true} becomes {@code 1} and
     * {@code false} becomes {@code 0}.
     *
     * @param value the boolean value
     * @return a new light level with value 1 or 0
     * @since 0.0.5
     */
    @Contract("_ -> new")
    public static @NonNull LightLevel of(boolean value) {
        if (value) {
            return new LightLevel(1);
        }
        return new LightLevel(0);
    }

    /**
     * Parses a decimal string as a {@code byte} and clamps it to the valid
     * light-level range. Strings outside the {@code byte} range or otherwise
     * not numeric return {@link #NULL}.
     *
     * @param value the string to parse, may be {@code null}
     * @return a new light level, or {@link #NULL} when parsing fails
     * @since 0.0.5
     */
    public static LightLevel of(String value) {
        try {
            return of(Byte.parseByte(value));
        } catch (NumberFormatException e) {
            return NULL;
        }
    }

    /**
     * Returns the given light level, or {@link #NULL} when it is {@code null}.
     * No new instance is created for a non-null argument.
     *
     * @param lightLevel the light level, may be {@code null}
     * @return {@code lightLevel}, or {@link #NULL} if it is {@code null}
     * @since 0.0.5
     */
    public static LightLevel of(LightLevel lightLevel) {
        if (lightLevel == null) return NULL;
        return lightLevel;
    }

    /**
     * I'll give you a big zero.
     *
     * <p>
     *     <h2>awa</h2>
     *     <br><br>
     *     <h1>O</h1>
     *     <br><br>
     *     <h2>¯\(°_o)/¯</h2>
     * </p>
     *
     * @return Return a big duck egg.
     * @since 0.0.5
     */
    public static LightLevel of() {
        return MIN;
    }

    /**
     * awa
     * @param o objects
     * @return level
     */
    public static LightLevel of(Object... o) {
        if (o == null) return NULL;
        return of(o.length);
    }

    /**
     * Returns the stored light level.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    public byte getValue() {
        return value;
    }

    /**
     * Returns the light level as a {@code byte}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public byte byteValue() {
        return value;
    }

    /**
     * Returns the light level as a {@code short}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public short shortValue() {
        return value;
    }

    /**
     * Returns the light level as an {@code int}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public int intValue() {
        return value;
    }

    /**
     * Returns the light level as a {@code long}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public long longValue() {
        return value;
    }

    /**
     * Returns the light level as a {@code float}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public float floatValue() {
        return value;
    }

    /**
     * Returns the light level as a {@code double}.
     *
     * @return the light level in the range 0–15
     * @since 0.0.5
     */
    @Override
    public double doubleValue() {
        return value;
    }

    /**
     * Returns the decimal string representation of the light level.
     *
     * @return the light level as a decimal string
     * @since 0.0.5
     */
    @Override
    public String toString() {
        return String.valueOf(value);
    }

    /**
     * Compares this light level with another object by value.
     *
     * @param object the object to compare with
     * @return {@code true} if {@code object} is a {@code LightLevel} with the same value
     * @since 0.0.5
     */
    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        LightLevel that = (LightLevel) object;
        return value == that.value;
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of the stored value
     * @since 0.0.5
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    /**
     * No-op finalizer retained for compatibility.
     *
     * @since 0.0.5
     */
    @Override
    @SuppressWarnings("removal")
    protected void finalize() {

    }

    /**
     * Creates a new light level with the same value.
     *
     * @return a new light level with the same value
     * @since 0.0.5
     */
    @Override
    public LightLevel clone() {
        try {
            return (LightLevel) super.clone();
        } catch (Throwable e) {
            return new LightLevel(value);
        }
    }

    /**
     * Creates a copy of this light level.
     *
     * @return a new light level with the same value
     * @since 0.0.5
     */
    @Override
    @Contract(" -> new")
    public @NonNull LightLevel copy() {
        return new LightLevel(value);
    }

    /**
     * Describes this light level as an {@link Integer} constant descriptor.
     * Resolving the descriptor produces an {@code Integer} with the same value,
     * not a {@code LightLevel} instance.
     *
     * @return an optional containing the integer descriptor of the light level
     * @since 0.0.5
     */
    @Override
    @Contract(value = " -> new", pure = true)
    public @NonNull Optional<? extends ConstantDesc> describeConstable() {
        return Optional.of((int) value);
    }

    /**
     * Compares this light level with another by numeric value.
     *
     * @param o the other light level, cannot be {@code null}
     * @return a negative value, zero, or a positive value as this level is
     *         less than, equal to, or greater than {@code o}
     * @throws NullPointerException if {@code o} is {@code null}
     * @since 0.0.5
     */
    @Override
    public int compareTo(@NonNull LightLevel o) {
        return Byte.compare(value, o.value);
    }

}
