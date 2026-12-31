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

import cn.jbge.block.BlockProperties;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Copyable;
import java.io.Serial;
import java.io.Serializable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * <h2>Properties</h2>
 *
 * <p>
 *     Used to provide attribute values with a restricted range for the attribute table.
 *     <br>
 *     The type range is limited to the four types enumerated in {@link PropertiesType}.
 *     <br>
 *     It is currently used to provide restricted property types within the range for {@link BlockProperties}.
 * </p>
 *
 * @since 0.0.4
 * @version 1.0
 * @author juicefries
 * @see BlockProperties
 * @see PropertiesType
 */
@ApiSign.ReadOnly(since = "0.0.4",throwOnWrite = false)
public final class Properties implements Copyable, Serializable {

    @Serial
    private final static long serialVersionUID = 54188L;

    /**
     * Properties value.
     * @since 0.0.4
     */
    public final Object value;

    /**
     * Construct a properties.
     * @param value The actual value passed in.
     * @throws NullPointerException The passed-in parameter cannot be null.
     * @throws IllegalArgumentException Thrown when the passed-in type does not match.
     * @since 0.0.4
     * @see PropertiesType
     */
    private Properties(Object value) throws NullPointerException,IllegalArgumentException {
        switch (value) {
            case null -> throw new NullPointerException("value is null!");
            case Integer integer -> this.value = integer;
            case Float floating -> this.value = floating;
            case Boolean bool -> this.value = bool;
            case String string -> this.value = string;
            default -> throw new IllegalArgumentException("Unsupported type!");
        }
    }

    /**
     * Get the stored value.
     *
     * @return the stored value, always an {@link Integer}, {@link Float}, {@link Boolean} or {@link String}
     * @since 0.0.4
     */
    public Object getValue() {
        return value;
    }

    /**
     * Get the type of the stored value.
     *
     * @return the matching {@link PropertiesType}
     * @throws IllegalArgumentException if the stored value is not a supported type
     * @since 0.0.4
     * @see PropertiesType
     */
    public PropertiesType getPropertiesType() {
        if (isInt()) return PropertiesType.Int;
        if (isBool()) return PropertiesType.Bool;
        if (isFloat()) return PropertiesType.Float;
        if (isString()) return PropertiesType.String;
        throw new IllegalArgumentException("Wrong type!");
    }

    /**
     * Read the stored value as an integer.
     *
     * <p>
     *     No conversion is performed; the value must already be an {@link Integer}.
     * </p>
     *
     * @return the stored integer value
     * @throws IllegalArgumentException if the stored value is not an integer
     * @since 0.0.4
     */
    public int getAsInt() {
        if (isInt()) {
            return (Integer) value;
        }
        throw new IllegalArgumentException("Wrong type! This type is not an integer!");
    }

    /**
     * Read the stored value as a boolean.
     *
     * <p>
     *     A {@link Boolean} is returned as is. A {@link String} is parsed with
     *     {@link Boolean#parseBoolean(String)}: only {@code "true"} in any letter case
     *     yields {@code true}, every other string yields {@code false}.
     *     Other types are not converted.
     * </p>
     *
     * @return the stored or parsed boolean value
     * @throws IllegalArgumentException if the stored value is neither a boolean nor a string
     * @since 0.0.4
     */
    public boolean getAsBool() {
        if (isBool()) {
            return (Boolean) value;
        }
        if (isString()) {
            return Boolean.parseBoolean((String) value);
        }
        throw new IllegalArgumentException("Wrong type! This type is not bool!");
    }

    /**
     * Read the stored value as a float.
     *
     * <p>
     *     A {@link Float} is returned as is; an {@link Integer} is widened to a float.
     *     Other types are not converted.
     * </p>
     *
     * @return the stored or widened float value
     * @throws IllegalArgumentException if the stored value is neither a float nor an integer
     * @since 0.0.4
     */
    public float getAsFloat() {
        if (isFloat()) {
            return (Float) value;
        }
        if (isInt()) {
            return getAsInt();
        }
        throw new IllegalArgumentException("Wrong type! This type is not a float!");
    }

    /**
     * Read the stored value as a string.
     *
     * <p>
     *     A {@link String} is returned as is. {@link Boolean}, {@link Integer} and {@link Float}
     *     are converted with {@link Object#toString()}.
     * </p>
     *
     * @return the stored or converted string value
     * @throws IllegalArgumentException if the stored value is not a supported type
     * @since 0.0.4
     */
    public String getAsString() {
        if (isString()) {
            return (String) value;
        }
        if (isBool()) {
            return ((Boolean) getAsBool()).toString();
        }
        if (isInt()) {
            return ((Integer) getAsInt()).toString();
        }
        if (isFloat()) {
            return ((Float) getAsFloat()).toString();
        }
        throw new IllegalArgumentException("Wrong type! This type is not a string!");
    }

    /**
     * Check whether the stored value is an {@link Integer}.
     *
     * @return {@code true} if the stored value is an integer
     * @since 0.0.4
     */
    public boolean isInt() {
        return value instanceof Integer;
    }

    /**
     * Check whether the stored value is a {@link Boolean}.
     *
     * @return {@code true} if the stored value is a boolean
     * @since 0.0.4
     */
    public boolean isBool() {
        return value instanceof Boolean;
    }

    /**
     * Check whether the stored value is a {@link Float}.
     *
     * @return {@code true} if the stored value is a float
     * @since 0.0.4
     */
    public boolean isFloat() {
        return value instanceof Float;
    }

    /**
     * Check whether the stored value is a {@link String}.
     *
     * @return {@code true} if the stored value is a string
     * @since 0.0.4
     */
    public boolean isString() {
        return value instanceof String;
    }

    /**
     * Create a copy of this properties.
     *
     * <p>
     *     The supported value types are immutable, so the copy shares the same value instance.
     * </p>
     *
     * @return a new {@code Properties} with the same value
     * @throws IllegalArgumentException if the stored value is not a supported type
     * @since 0.0.4
     */
    @Override
    @ApiSign.ReadOnly(since = "0.0.3",throwOnWrite = false)
    public @NotNull Properties copy() throws IllegalArgumentException {
        return new Properties(value);
    }

    /**
     * Return a string representation in the form {@code Properties[value]}.
     *
     * @return the string representation
     * @since 0.0.4
     */
    @Override
    public String toString() {
        return "Properties[" + value + "]";
    }

    /**
     * Create a {@code Properties} instance holding an integer value.
     *
     * @param i the integer value
     * @return a new properties with type {@link PropertiesType#Int}
     * @since 0.0.4
     */
    @Contract("_ -> new")
    public static @NotNull Properties integer(int i) {
        return new Properties(i);
    }

    /**
     * Create a {@code Properties} instance holding a float value.
     *
     * @param floating the floating-point value
     * @return a new properties with type {@link PropertiesType#Float}
     * @since 0.0.4
     */
    @Contract("_ -> new")
    public static @NotNull Properties floating(float floating) {
        return new Properties(floating);
    }

    /**
     * Create a {@code Properties} instance holding a boolean value.
     *
     * @param bool the boolean value
     * @return a new properties with type {@link PropertiesType#Bool}
     * @since 0.0.4
     */
    @Contract("_ -> new")
    public static @NotNull Properties bool(boolean bool) {
        return new Properties(bool);
    }

    /**
     * Create a {@code Properties} instance holding a string value.
     *
     * @param string the string value, must not be {@code null}
     * @return a new properties with type {@link PropertiesType#String}
     * @throws NullPointerException if {@code string} is null
     * @since 0.0.4
     */
    @Contract("null -> fail; !null -> new")
    public static @NotNull Properties string(String string) throws NullPointerException {
        if (string == null) {
            throw new NullPointerException("string is null!");
        }
        return new Properties(string);
    }

    /**
     * Create a {@code Properties} instance from a supported object.
     *
     * @param object the value to wrap, one of {@link Integer}, {@link Float}, {@link Boolean} or {@link String}
     * @return a new properties matching the object's type
     * @throws NullPointerException if {@code object} is null
     * @throws IllegalArgumentException if {@code object} is not an {@link Integer}, {@link Float}, {@link Boolean} or {@link String}
     * @since 0.0.4
     * @see PropertiesType
     */
    @Contract("null -> fail; !null -> new")
    public static @NotNull Properties object(Object object) throws NullPointerException {
        if (object == null) {
            throw new NullPointerException("object is null!");
        }
        return new Properties(object);
    }

}
