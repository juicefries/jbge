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
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class RegistryKey<T> {

    private final Identifier identifier;
    private final RegistryKey<?> parent;
    private final Map<Identifier, T> entries = new ConcurrentHashMap<>();
    private volatile boolean frozen;

    private RegistryKey(Identifier identifier, RegistryKey<?> parent) {
        this.identifier = Objects.requireNonNull(identifier, "identifier");
        this.parent = parent;
    }

    /**
     * Create a new registry key
     *
     * <p>
     *     Used to construct a registry key, the corresponding parent key can be null.
     * </p>
     *
     * @param identifier The identifier being used.
     * @param parent The parent key of the registry key.
     * @return Return a constructed registry key.
     * @param <T> Generic type of the registry key.
     * @since 0.0.1
     */
    @Contract("_, _ -> new")
    public static <T> @NonNull RegistryKey<T> build(Identifier identifier, RegistryKey<?> parent) {
        return new RegistryKey<>(identifier, parent);
    }

    /**
     * Register a value.
     *
     * @param key The identifier being used.
     * @param value The entered value.
     * @return Return the entered value.
     * @throws NullPointerException If the parameter entered is null, an exception is thrown.
     * @throws IllegalStateException An exception will be thrown if the registry key has already been frozen.
     * @throws IllegalStateException An exception will be thrown if the old value is not null.
     * @since 0.0.1
     */
    @SuppressWarnings("UnusedReturnValue")
    public T register(Identifier key, T value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        if (frozen) {
            throw new IllegalStateException("registry is frozen: " + identifier);
        }
        T old = entries.putIfAbsent(key, value);
        if (old != null) {
            throw new IllegalStateException("duplicate key: " + key + " in " + identifier);
        }
        return value;
    }

    public T register(Registrable<T> val) {
        Objects.requireNonNull(val, "val");
        return register(val.getIdentifier(), val.quote());
    }

    /** 取，取不到返回 {@code null}。 */
    public T get(Identifier key) {
        return entries.get(key);
    }

    /** 取，取不到返回给定的兜底值。 */
    public T getOrDefault(Identifier key, T fallback) {
        return entries.getOrDefault(key, fallback);
    }

    public boolean contains(Identifier key) {
        return entries.containsKey(key);
    }

    public int size() {
        return entries.size();
    }

    /**
     * Read-only view.
     * @return Return to read-only view.
     * @since 0.0.1
     */
    @ApiSign.ReadOnly(since = "0.0.1")
    public @NonNull @UnmodifiableView Set<Map.Entry<Identifier, T>> entrySet() {
        return Collections.unmodifiableSet(entries.entrySet());
    }

    /**
     * Freeze, then refuse to write.
     *
     * <p>
     *     After calling, the registry key will be locked,
     *     <br>
     *     and subsequent writes will throw an exception.
     * </p>
     *
     * @since 0.0.1
     * @deprecated I don't have any fixed ideas at the moment.
     */
    @Deprecated(since = "0.0.1")
    public void freeze() {
        frozen = true;
    }

    /**
     * Check the current registry key demonstration freeze.
     * @return Get the current registry key demonstration freeze.
     * @since 0.0.1
     * @deprecated I don't have any ideas for calling.
     */
    @Deprecated(since = "0.0.1")
    public boolean isFrozen() {
        return frozen;
    }

    public Identifier getIdentifier() {
        return identifier;
    }

    /**
     * Get the parent item.
     * @return Return to the parent item.
     * @since 0.0.1
     */
    public RegistryKey<?> getParent() {
        return parent;
    }

    @Override
    public String toString() {
        return "RegistryKey[" + identifier + ", size=" + entries.size() + "]";
    }
}
