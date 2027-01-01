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

import java.io.Serial;
import java.io.Serializable;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * <h2>PropertiesMap</h2>
 *
 * <p>
 *     A serializable, insertion-ordered property table mapping
 *     {@link Identifier} keys to {@link Properties} values.
 *     <br>
 *     Keys and values cannot be {@code null}; values are limited to
 *     {@link Properties}, which in turn only accepts the types listed in
 *     {@link PropertiesType}.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @see Properties
 * @see PropertiesType
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 */
@ApiStatus.Experimental
public class PropertiesMap extends AbstractMap<Identifier, Properties>
        implements Registrable2<PropertiesMap>, Serializable {

    @Serial
    private final static long serialVersionUID = 0x51145141919810L;

    public final Identifier identifier;
    private final Map<Identifier, Properties> map = new LinkedHashMap<>();

    public PropertiesMap(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
    }

    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    /**
     * Stores a property value under the given identifier.
     *
     * @param identifier the property key, cannot be {@code null}
     * @param properties the property value, cannot be {@code null}
     * @return the previous value associated with {@code identifier}, or {@code null}
     * @throws NullPointerException if {@code identifier} or {@code properties} is {@code null}
     * @since 0.0.5
     */
    @Override
    public @Nullable Properties put(Identifier identifier, Properties properties) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (properties == null) {
            throw new NullPointerException("properties are null!");
        }
        return map.put(identifier, properties);
    }

    /**
     * Stores an integer property under the given identifier.
     *
     * @param identifier the property key, cannot be {@code null}
     * @param integer the integer value
     * @return the previous value associated with {@code identifier}, or {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.5
     */
    public @Nullable Properties put(@NotNull Identifier identifier, int integer) {
        return put(identifier, Properties.integer(integer));
    }

    /**
     * Stores a boolean property under the given identifier.
     *
     * @param identifier the property key, cannot be {@code null}
     * @param bool the boolean value
     * @return the previous value associated with {@code identifier}, or {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.5
     */
    public @Nullable Properties put(@NotNull Identifier identifier, boolean bool) {
        return put(identifier, Properties.bool(bool));
    }

    /**
     * Stores a floating-point property under the given identifier.
     *
     * @param identifier the property key, cannot be {@code null}
     * @param floating the floating-point value
     * @return the previous value associated with {@code identifier}, or {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.5
     */
    public @Nullable Properties put(@NotNull Identifier identifier, float floating) {
        return put(identifier, Properties.floating(floating));
    }

    /**
     * Stores a string property under the given identifier.
     *
     * @param identifier the property key, cannot be {@code null}
     * @param string the string value, cannot be {@code null}
     * @return the previous value associated with {@code identifier}, or {@code null}
     * @throws NullPointerException if {@code identifier} or {@code string} is {@code null}
     * @since 0.0.5
     */
    public @Nullable Properties put(@NotNull Identifier identifier, @NotNull String string) {
        return put(identifier, Properties.string(string));
    }

    /**
     * Copies all entries from the supplied map into this property table.
     *
     * @param entries the entries to add, cannot be {@code null}
     * @throws NullPointerException if {@code entries} or any key or value is {@code null}
     * @since 0.0.5
     */
    @Override
    public void putAll(@NotNull Map<? extends Identifier, ? extends Properties> entries) {
        if (entries == null) {
            throw new NullPointerException("map is null!");
        }
        for (Entry<? extends Identifier, ? extends Properties> entry : entries.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Returns the property stored under the given identifier.
     *
     * @param key the property key, cannot be {@code null}
     * @return the stored property, or {@code null} if no entry exists
     * @throws NullPointerException if {@code key} is {@code null}
     * @since 0.0.5
     */
    @Override
    public @Nullable Properties get(Object key) {
        checkKey(key);
        return map.get(key);
    }

    /**
     * Returns whether a property is stored under the given identifier.
     *
     * @param key the property key, cannot be {@code null}
     * @return {@code true} if the key exists
     * @throws NullPointerException if {@code key} is {@code null}
     * @since 0.0.5
     */
    @Override
    public boolean containsKey(Object key) {
        checkKey(key);
        return map.containsKey(key);
    }

    /**
     * Returns whether any entry has the given value.
     *
     * @param value the property value, cannot be {@code null}
     * @return {@code true} if a matching value exists
     * @throws NullPointerException if {@code value} is {@code null}
     * @since 0.0.5
     */
    @Override
    public boolean containsValue(Object value) {
        if (value == null) {
            throw new NullPointerException("value is null!");
        }
        return map.containsValue(value);
    }

    /**
     * Removes the property stored under the given identifier.
     *
     * @param key the property key, cannot be {@code null}
     * @return the removed property, or {@code null} if no entry existed
     * @throws NullPointerException if {@code key} is {@code null}
     * @since 0.0.5
     */
    @Override
    public @Nullable Properties remove(Object key) {
        checkKey(key);
        return map.remove(key);
    }

    /**
     * Returns the number of properties in this table.
     *
     * @return the number of entries
     * @since 0.0.5
     */
    @Override
    public int size() {
        return map.size();
    }

    /**
     * Returns whether this table contains no properties.
     *
     * @return {@code true} if empty
     * @since 0.0.5
     */
    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    /**
     * Removes all properties from this table.
     *
     * @since 0.0.5
     */
    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Returns a backed entry set in insertion order. Entry values can be
     * replaced through {@link Entry#setValue(Object)}, but cannot be set to
     * {@code null}.
     *
     * @return the entry set
     * @since 0.0.5
     */
    @Override
    public @NotNull Set<Entry<Identifier, Properties>> entrySet() {
        return new AbstractSet<>() {
            @Override
            public @NotNull Iterator<Entry<Identifier, Properties>> iterator() {
                Iterator<Entry<Identifier, Properties>> iterator = map.entrySet().iterator();
                return new Iterator<>() {
                    @Override
                    public boolean hasNext() {
                        return iterator.hasNext();
                    }

                    @Override
                    public Entry<Identifier, Properties> next() {
                        Entry<Identifier, Properties> entry = iterator.next();
                        return new SimpleEntry<>(entry.getKey(), entry.getValue()) {
                            @Override
                            public Properties setValue(Properties value) {
                                if (value == null) {
                                    throw new NullPointerException("properties are null!");
                                }
                                return entry.setValue(value);
                            }
                        };
                    }

                    @Override
                    public void remove() {
                        iterator.remove();
                    }
                };
            }

            @Override
            public int size() {
                return map.size();
            }

            @Override
            public void clear() {
                map.clear();
            }
        };
    }

    private static void checkKey(Object key) {
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
    }

}
