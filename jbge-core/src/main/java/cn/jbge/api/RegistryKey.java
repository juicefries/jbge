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
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <h2>RegistryKey</h2>
 *
 * <p>
 *     A named registry table mapping identifiers to values, optionally nested
 *     under a parent registry key.
 *     <br>
 *     A registry key, its parent chain and its entries are serializable; the
 *     registered values must be serializable for serialization to succeed.
 *     <br>
 *     Read operations are lock-free, while registration uses the concurrent
 *     backing map.
 *     <br>
 *     After {@link #lockout()} is called, registration throws
 *     {@link IllegalStateException}. Locking is permanent and idempotent.
 * </p>
 *
 * @param <T> type of the registered values
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @since 0.0.1
 * @version 1.0
 * @see Lockable
 * @see Registrable
 * @see Identifier
 */
public final class RegistryKey<T> implements Registrable<RegistryKey<T>>, Lockable, Serializable {

    /**
     * Serialization version UID.
     */
    @Serial
    private final static long serialVersionUID = 0x2B001L;

    /**
     * The identifier of this registry key.
     * @since 0.0.1
     * @see Identifier
     */
    private final Identifier identifier;

    /**
     * The parent registry key, or {@code null} for a root registry.
     * @since 0.0.1
     */
    private final RegistryKey<?> parent;

    /**
     * Registry entries indexed by identifier.
     * @since 0.0.1
     * @see Identifier
     */
    private final Map<Identifier, T> entries = new ConcurrentHashMap<>();

    /**
     * Lockout flag.
     * @since 0.0.4
     */
    private final AtomicBoolean lockout = new AtomicBoolean(false);

    /**
     * <h2>RegistryKey</h2>
     *
     * <p>
     *     Creates an empty, unlocked registry key.
     * </p>
     *
     * @param identifier the registry identifier, cannot be {@code null}
     * @param parent the parent registry key, may be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.1
     */
    private RegistryKey(@NonNull Identifier identifier, @Nullable RegistryKey<?> parent) {
        this.identifier = Objects.requireNonNull(identifier, "identifier");
        this.parent = parent;
    }

    /**
     * <h2>build</h2>
     *
     * <p>
     *     Creates a new, unlocked registry key.
     * </p>
     *
     * @param identifier the registry identifier, cannot be {@code null}
     * @param parent the parent registry key, may be {@code null}
     * @param <T> the type of values stored in the registry
     * @return the new registry key
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.1
     */
    @Contract("_, _ -> new")
    public static <T> @NonNull RegistryKey<T> build(@NonNull Identifier identifier, @Nullable RegistryKey<?> parent) {
        return new RegistryKey<>(identifier, parent);
    }

    /**
     * <h2>register</h2>
     *
     * <p>
     *     Registers a value under the given identifier.
     *     <br>
     *     The registry must be unlocked and the identifier must not already be
     *     registered.
     * </p>
     *
     * @param key the identifier to register, cannot be {@code null}
     * @param value the value to register, cannot be {@code null}
     * @return the registered value
     * @throws IllegalStateException if this registry has been locked or the identifier is already registered
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     * @since 0.0.1
     * @see #register(Registrable)
     */
    @Contract("_, _ -> param2")
    @SuppressWarnings("UnusedReturnValue")
    public T register(@NonNull Identifier key, @NonNull T value) throws IllegalStateException, NullPointerException {
        checkLockout();
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        T old = entries.putIfAbsent(key, value);
        if (old != null) {
            throw new IllegalStateException("duplicate key: " + key + " in " + identifier);
        }
        return value;
    }

    /**
     * <h2>register</h2>
     *
     * <p>
     *     Registers a registrable value under its own identifier.
     * </p>
     *
     * @param val the registrable value, cannot be {@code null}
     * @return the registered value
     * @throws IllegalStateException if this registry has been locked or the identifier is already registered
     * @throws NullPointerException if {@code val} is {@code null}
     * @since 0.0.1
     * @see #register(Identifier, Object)
     */
    public T register(@NonNull Registrable<T> val) throws IllegalStateException, NullPointerException {
        Objects.requireNonNull(val, "val");
        return register(val.getIdentifier(), val.quote());
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the value associated with the given identifier.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param key the identifier to look up, cannot be {@code null}
     * @return the registered value, or {@code null} if no value is registered
     * @throws NullPointerException if {@code key} is {@code null}
     * @since 0.0.1
     * @see #get(Registrable)
     */
    public @Nullable T get(@NonNull Identifier key) throws NullPointerException {
        Objects.requireNonNull(key, "key");
        return entries.get(key);
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the value registered for a registrable value's identifier.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param registrable the registrable value, cannot be {@code null}
     * @return the registered value, or {@code null} if no value is registered
     * @throws NullPointerException if {@code registrable} is {@code null}
     * @since 0.0.1
     * @see #get(Identifier)
     */
    public @Nullable T get(@NonNull Registrable<T> registrable) throws NullPointerException {
        Objects.requireNonNull(registrable, "registrable");
        return get(registrable.getIdentifier());
    }

    /**
     * <h2>getOrDefault</h2>
     *
     * <p>
     *     Gets the value associated with the given identifier, or returns the
     *     supplied fallback if no value is registered.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param key the identifier to look up, cannot be {@code null}
     * @param fallback the value to return if no value is registered, may be {@code null}
     * @return the registered value, or {@code fallback} if none is registered
     * @throws NullPointerException if {@code key} is {@code null}
     * @since 0.0.4
     * @see #getOrDefault(Registrable, Object)
     */
    public @Nullable T getOrDefault(@NonNull Identifier key, @Nullable T fallback) throws NullPointerException {
        Objects.requireNonNull(key, "key");
        return entries.getOrDefault(key, fallback);
    }

    /**
     * <h2>getOrDefault</h2>
     *
     * <p>
     *     Gets the value registered for a registrable value's identifier, or
     *     returns the supplied fallback if no value is registered.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param registrable the registrable value, cannot be {@code null}
     * @param fallback the value to return if no value is registered, may be {@code null}
     * @return the registered value, or {@code fallback} if none is registered
     * @throws NullPointerException if {@code registrable} is {@code null}
     * @since 0.0.4
     * @see #getOrDefault(Identifier, Object)
     */
    @SuppressWarnings("unused")
    public @Nullable T getOrDefault(@NonNull Registrable<T> registrable, @Nullable T fallback) throws NullPointerException {
        Objects.requireNonNull(registrable, "registrable");
        return getOrDefault(registrable.getIdentifier(), fallback);
    }

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether a value is registered under the given identifier.
     *     <br>
     *     This is a lock-free lookup, and {@code null} is treated as absent.
     * </p>
     *
     * @param key the identifier to check; {@code null} is treated as absent
     * @return {@code true} if a value is registered, otherwise {@code false}
     * @since 0.0.1
     * @see #contains(Registrable)
     */
    public boolean contains(@Nullable Identifier key) {
        return key != null && entries.containsKey(key);
    }

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether a value is registered under a registrable value's
     *     identifier.
     *     <br>
     *     This is a lock-free lookup, and {@code null} is treated as absent.
     * </p>
     *
     * @param registrable the registrable value to check; {@code null} is treated as absent
     * @return {@code true} if a value is registered, otherwise {@code false}
     * @since 0.0.1
     * @see #contains(Identifier)
     */
    public boolean contains(@Nullable Registrable<T> registrable) {
        return registrable != null && contains(registrable.getIdentifier());
    }

    /**
     * <h2>size</h2>
     *
     * <p>
     *     Returns the number of registered values.
     * </p>
     *
     * @return the number of registered values
     * @since 0.0.1
     */
    public int size() {
        return entries.size();
    }

    /**
     * <h2>isEmpty</h2>
     *
     * <p>
     *     Checks whether no values are registered.
     * </p>
     *
     * @return {@code true} if the registry is empty, otherwise {@code false}
     * @since 0.0.4
     * @see #isNonEmpty()
     */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /**
     * <h2>isNonEmpty</h2>
     *
     * <p>
     *     Checks whether at least one value is registered.
     * </p>
     *
     * @return {@code true} if the registry contains at least one value, otherwise {@code false}
     * @since 0.0.4
     * @see #isEmpty()
     */
    public boolean isNonEmpty() {
        return !entries.isEmpty();
    }

    /**
     * <h2>entrySet</h2>
     *
     * <p>
     *     Returns a read-only live view of the registered entries.
     *     <br>
     *     The entries themselves are read-only; attempts to modify them throw
     *     {@link UnsupportedOperationException}.
     * </p>
     *
     * @return a read-only view of the registry entries
     * @since 0.0.1
     */
    @ApiSign.ReadOnly(since = "0.0.1")
    public @NonNull @UnmodifiableView Set<Map.Entry<Identifier, T>> entrySet() {
        return Collections.unmodifiableMap(entries).entrySet();
    }

    /**
     * <h2>lockout</h2>
     *
     * <p>
     *     Locks this registry so that registration operations are rejected.
     *     <br>
     *     Calling this method more than once has no additional effect.
     * </p>
     *
     * @since 0.0.4
     */
    @Override
    public void lockout() {
        lockout.compareAndSet(false, true);
    }

    /**
     * <h2>isLockout</h2>
     *
     * <p>
     *     Checks whether this registry has been locked.
     * </p>
     *
     * @return {@code true} if this registry is locked, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean isLockout() {
        return lockout.get();
    }

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the identifier of this registry key.
     * </p>
     *
     * @return the registry identifier
     * @since 0.0.1
     * @see Identifier
     */
    @Override
    public @NonNull Identifier getIdentifier() {
        return identifier;
    }

    /**
     * <h2>quote</h2>
     *
     * <p>
     *     Returns this registry key.
     * </p>
     *
     * @return this registry key
     * @since 0.0.1
     */
    @Override
    public RegistryKey<T> quote() {
        return this;
    }

    /**
     * <h2>oneself</h2>
     *
     * <p>
     *     Returns this registry key as a {@link Registrable}.
     * </p>
     *
     * @return this registry key
     * @since 0.0.4
     */
    @Override
    public Registrable<RegistryKey<T>> oneself() {
        return this;
    }

    /**
     * <h2>getParent</h2>
     *
     * <p>
     *     Returns the parent registry key.
     * </p>
     *
     * @return the parent registry key, or {@code null} if this is a root registry
     * @since 0.0.1
     */
    public @Nullable RegistryKey<?> getParent() {
        return parent;
    }

    /**
     * <h2>toString</h2>
     *
     * <p>
     *     Returns a string representation containing the identifier, the number
     *     of registered entries and the lock state.
     * </p>
     *
     * @return the string representation of this registry key
     * @since 0.0.1
     */
    @Override
    public String toString() {
        return "RegistryKey[" + identifier + ", size=" + entries.size() + ", lockout=" + isLockout() + "]";
    }
}
