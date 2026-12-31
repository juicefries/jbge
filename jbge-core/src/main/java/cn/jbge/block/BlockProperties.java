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

package cn.jbge.block;

import cn.jbge.api.Identifier;
import cn.jbge.api.Lockable;
import cn.jbge.api.Properties;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Copyable;
import io.github.juicefries.fct.util.LinkedHashSheet;
import io.github.juicefries.fct.util.Lock;
import io.github.juicefries.fct.util.Sheet;
import java.io.Serial;
import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <h2>BlockProperties</h2>
 *
 * <p>
 *     A mutable collection of block properties, grouped by identifier and property key.
 *     <br>
 *     Each group is identified by an {@link Identifier} and stores named {@link Properties}
 *     values.
 *     <br>
 *     Entries can be added, replaced and removed until the collection is locked by
 *     {@link #lockout()}, after which write operations throw {@link IllegalStateException}.
 *     <br>
 *     The collection can be copied with {@link #copy()}.
 * </p>
 *
 * @since 0.0.4
 * @version 1.0
 * @see Lockable
 * @see Copyable
 * @see Properties
 * @author juicefries
 */
public final class BlockProperties implements Lockable, Copyable, Serializable {

    private static final Logger log = LogManager.getLogger(BlockProperties.class);

    @Serial
    private final static long serialVersionUID = 54188L;

    /**
     * Lock the flag bit.
     * @since 0.0.4
     */
    private final AtomicBoolean lockout = new AtomicBoolean(false);

    /**
     * Sheet, used to store block properties.
     * @since 0.0.4
     * @see Sheet
     * @see LinkedHashSheet
     * @see Identifier
     * @see Properties
     */
    private final Sheet<Identifier,String, Properties> sheet = new LinkedHashSheet<>();

    /**
     * Write lock, all write operations will eventually use it.
     * @since 0.0.4
     * @see Lock
     */
    private final Lock writeLock = Lock.build(BlockProperties.class,"WriteLock");

    /**
     * <h2>BlockProperties</h2>
     *
     * <p>
     *     Creates an empty, unlocked block properties collection.
     * </p>
     *
     * @since 0.0.4
     */
    public BlockProperties() {

    }

    // ========================= PUT =========================

    /**
     * <h2>put</h2>
     *
     * <p>
     *     Stores a property under the specified identifier and key.
     *     <br>
     *     If the key already exists in the group, its value is replaced.
     * </p>
     *
     * @param id the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @param properties the property value, cannot be {@code null}
     * @return the previous value associated with the key, or {@code null} if there was none
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code id}, {@code key} or {@code properties} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _, _ -> fail; !null, null, _ -> fail; !null, !null, null -> fail")
    public @Nullable Properties put(Identifier id, String key, Properties properties) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (id == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        if (properties == null) {
            throw new NullPointerException("properties are null!");
        }

        Properties result = sheet.get(id,key);
        synchronized (writeLock) {
            sheet.put(id, key, properties);
        }
        return result;
    }

    /**
     * <h2>put</h2>
     *
     * <p>
     *     Stores an integer property under the specified identifier and key.
     * </p>
     *
     * @param id the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @param integer the integer value
     * @return the previous value associated with the key, or {@code null} if there was none
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code id} or {@code key} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _, _ -> fail; !null, null, _ -> fail")
    public @Nullable Properties put(Identifier id, String key, int integer) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (id == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        return put(id,key,Properties.integer(integer));
    }

    /**
     * <h2>put</h2>
     *
     * <p>
     *     Stores a boolean property under the specified identifier and key.
     * </p>
     *
     * @param id the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @param bool the boolean value
     * @return the previous value associated with the key, or {@code null} if there was none
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code id} or {@code key} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _, _ -> fail; !null, null, _ -> fail")
    public @Nullable Properties put(Identifier id, String key, boolean bool) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (id == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        return put(id,key,Properties.bool(bool));
    }

    /**
     * <h2>put</h2>
     *
     * <p>
     *     Stores a floating-point property under the specified identifier and key.
     * </p>
     *
     * @param id the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @param floating the floating-point value
     * @return the previous value associated with the key, or {@code null} if there was none
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code id} or {@code key} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _, _ -> fail; !null, null, _ -> fail")
    public @Nullable Properties put(Identifier id,String key,float floating) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (id == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        return put(id,key,Properties.floating(floating));
    }

    /**
     * <h2>put</h2>
     *
     * <p>
     *     Stores a string property under the specified identifier and key.
     * </p>
     *
     * @param id the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @param string the string value, cannot be {@code null}
     * @return the previous value associated with the key, or {@code null} if there was none
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code id}, {@code key} or {@code string} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _, _ -> fail; !null, null, _ -> fail; !null, !null, null -> fail")
    public @Nullable Properties put(Identifier id, String key, String string) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (id == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        if (string == null) {
            throw new NullPointerException("string is null!");
        }
        return put(id,key,Properties.string(string));
    }

    /**
     * <h2>putGroup</h2>
     *
     * <p>
     *     Stores all entries of the supplied map under the specified identifier.
     *     <br>
     *     Null entries and entries with a {@code null} key are skipped.
     *     <br>
     *     Entries with a {@code null} value are also skipped and logged at trace level.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @param map the properties to store, cannot be {@code null}
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code identifier} or {@code map} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public void putGroup(Identifier identifier,Map<String,Properties> map) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (map == null) {
            throw new NullPointerException("map is null!");
        }
        var entries = map.entrySet();
        for (var entry : entries) {
            if (entry == null) continue;
            String key = entry.getKey();
            Properties properties = entry.getValue();
            if (key == null) continue;

            if (properties == null) {
                log.trace("The corresponding value for key: {} is null and has been skipped for writing.",key);
                continue;
            }
            put(identifier,key,properties);
        }
    }

    /**
     * <h2>putAll</h2>
     *
     * <p>
     *     Copies all entries from the supplied sheet into this collection.
     *     <br>
     *     Null identifiers, keys and property values are skipped.
     * </p>
     *
     * @param sheet the sheet whose entries will be copied, cannot be {@code null}
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code sheet} is {@code null}
     * @since 0.0.4
     */
    public void putAll(Sheet<Identifier,String,Properties> sheet) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (sheet == null) {
            throw new NullPointerException("sheet is null!");
        }
        var copied = sheet.copy();
        for (Identifier identifier : copied.groups()) {
            if (identifier == null) continue;
            for (var key : copied.keys()) {
                if (key == null) continue;
                Properties properties = sheet.get(identifier,key);
                if (properties == null) {
                    log.trace("Identifier: {} The value of Properties: {} under the group is null, skipping writing.",identifier,key);
                    continue;
                }
                put(identifier,key,properties);
            }
        }
    }

    /**
     * <h2>putAll</h2>
     *
     * <p>
     *     Copies all entries from another block properties collection into this collection.
     * </p>
     *
     * @param blockProperties the collection to copy from, cannot be {@code null}
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code blockProperties} is {@code null}
     * @since 0.0.4
     */
    public void putAll(BlockProperties blockProperties) {
        checkLockout();
        if (blockProperties == null) {
            throw new NullPointerException("blockProperties is null!");
        }
        BlockProperties bp = blockProperties.copy();
        putAll(bp.getSheet());
    }

    // ========================= GET =========================

    /**
     * <h2>isLockout</h2>
     *
     * <p>
     *     Checks whether this collection has been locked out.
     * </p>
     *
     * @return {@code true} if this collection is locked, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean isLockout() {
        return lockout.get();
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the property value associated with the specified identifier and key.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @return the property value, or {@code null} if the group or key does not exist
     * @throws NullPointerException if {@code identifier} or {@code key} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public @Nullable Properties get(Identifier identifier, String key) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        if (!contains(identifier)) {
            return null;
        }
        return sheet.get(identifier, key);
    }

    /**
     * <h2>keys</h2>
     *
     * <p>
     *     Returns the property keys stored in the specified group.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @return the keys in the group, or an empty collection if the group does not exist
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     */
    @Contract("null -> fail")
    @ApiSign.ReadOnly(since = "0.0.4")
    public @NotNull Collection<String> keys(Identifier identifier) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (!contains(identifier)) {
            return Set.of();
        }
        Collection<String> keys = sheet.getKeys(identifier);
        if (keys == null) {
            return Set.of();
        }
        return keys;
    }

    /**
     * <h2>entrySet</h2>
     *
     * <p>
     *     Returns all key-value entries in the specified group.
     *     <br>
     *     The returned set is a snapshot of the group and keeps the key iteration order.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @return the entries in the group, or an empty set if the group does not exist
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     */
    @Contract("null -> fail")
    @ApiSign.ReadOnly(since = "0.0.4")
    public Set<Map.Entry<String,Properties>> entrySet(Identifier identifier) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (!contains(identifier)) {
            return Set.of();
        }

        // 创建一个map
        final LinkedHashMap<String,Properties> map = new LinkedHashMap<>();
        // 构建目标
        final Collection<String> keys = keys(identifier);
        // 写
        keys.forEach(key -> map.put(key,get(identifier,key)));
        return map.entrySet();
    }

    /**
     * <h2>getIdentifiers</h2>
     *
     * <p>
     *     Returns the identifiers of all groups in this collection.
     * </p>
     *
     * @return the group identifiers, or an empty collection if there are no groups
     * @since 0.0.4
     */
    public @NotNull Collection<Identifier> getIdentifiers() {
        return sheet.groups();
    }

    // ========================= CONTAINS =========================

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether the specified group exists.
     * </p>
     *
     * @param identifier the group identifier; {@code null} is treated as absent
     * @return {@code true} if the group exists, otherwise {@code false}
     * @since 0.0.4
     */
    @Contract("null -> false")
    public boolean contains(Identifier identifier) {
        if (identifier == null) {
            return false;
        }
        return sheet.containsGroup(identifier);
    }

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether the specified group contains the given key.
     * </p>
     *
     * @param identifier the group identifier; {@code null} is treated as absent
     * @param key the property key; {@code null} is treated as absent
     * @return {@code true} if the group and key exist, otherwise {@code false}
     * @since 0.0.4
     */
    @Contract("null, _ -> false; !null, null -> false")
    public boolean contains(Identifier identifier,String key) {
        if (identifier == null) {
            return false;
        }
        if (key == null) {
            return false;
        }
        if (!contains(identifier)) {
            return false;
        }
        return sheet.contains(identifier, key);
    }

    // ========================= REMOVE =========================

    /**
     * <h2>remove</h2>
     *
     * <p>
     *     Removes the property under the specified identifier and key.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @param key the property key, cannot be {@code null}
     * @return the removed value, or {@code null} if the group or key did not exist
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code identifier} or {@code key} is {@code null}
     * @since 0.0.4
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public @Nullable Properties remove(Identifier identifier, String key) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        return sheet.remove(identifier, key);
    }

    /**
     * <h2>remove</h2>
     *
     * <p>
     *     Removes the entire group for the specified identifier.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @return the entries that were in the group, or an empty set if the group did not exist
     * @throws IllegalStateException if this collection has been locked
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     */
    @Contract("null -> fail")
    public @NotNull Set<Map.Entry<String, Properties>> remove(Identifier identifier) throws
            IllegalStateException,
            NullPointerException
    {
        checkLockout();
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        var entries = entrySet(identifier);
        sheet.removeGroup(identifier);
        if (entries == null) {
            return Set.of();
        }
        return entries;
    }

    /**
     * <h2>clear</h2>
     *
     * <p>
     *     Removes all groups and properties from this collection.
     * </p>
     *
     * @throws IllegalStateException if this collection has been locked
     * @since 0.0.4
     */
    public void clear() throws IllegalStateException {
        checkLockout();
        sheet.clear();
    }

    // ========================= OTM =========================

    /**
     * <h2>checkLockout</h2>
     *
     * <p>
     *     Verifies that this collection is not locked.
     * </p>
     *
     * @throws IllegalStateException if this collection has been locked
     * @since 0.0.4
     */
    @Override
    public void checkLockout() throws IllegalStateException {
        if (isLockout()) {
            throw new IllegalStateException("The current block properties has been locked!");
        }
    }

    /**
     * <h2>checkNotLocked</h2>
     *
     * <p>
     *     Verifies that this collection is locked.
     * </p>
     *
     * @throws IllegalStateException if this collection has not been locked yet
     * @since 0.0.4
     */
    @Override
    public void checkNotLocked() throws IllegalStateException {
        if (!isLockout()) {
            throw new IllegalStateException("The current block properties are not locked yet!");
        }
    }

    /**
     * <h2>lockout</h2>
     *
     * <p>
     *     Locks this collection so that write operations are rejected.
     *     <br>
     *     Calling this method more than once has no additional effect.
     * </p>
     *
     * @since 0.0.4
     */
    @Override
    public void lockout() {
        lockout.compareAndSet(false,true);
    }

    /**
     * <h2>copy</h2>
     *
     * <p>
     *     Returns a copy of this collection.
     *     <br>
     *     The new collection contains the same entries and is unlocked, even if this
     *     collection has been locked.
     * </p>
     *
     * @return an unlocked copy of this collection
     * @since 0.0.4
     */
    @Override
    public @NotNull BlockProperties copy() {
        BlockProperties bp = new BlockProperties();
        bp.putAll(sheet);
        return bp;
    }

    /**
     * <h2>getSheet</h2>
     *
     * <p>
     *     Returns a copy of the underlying sheet containing all groups and properties.
     * </p>
     *
     * @return a copy of the sheet
     * @since 0.0.4
     */
    public Sheet<Identifier, String, Properties> getSheet() {
        return sheet.copy();
    }

    // ========================= CODE =========================

    /**
     * <h2>toCode</h2>
     *
     * <p>
     *     Returns a multi-line, indented JSON-style representation for debugging and
     *     visualization.
     *     <br>
     *     Identifiers and keys are quoted, and each property is written on its own line.
     * </p>
     *
     * @return the formatted block properties
     * @see #toJsonCode()
     * @since 0.0.4
     */
    public @NotNull String toCode() {
        return formatCode(true);
    }

    /**
     * <h2>toJsonCode</h2>
     *
     * <p>
     *     Returns the block properties as a flat JSON string without line breaks or
     *     indentation.
     *     <br>
     *     The output contains the same entries and values as {@link #toCode()}.
     * </p>
     *
     * @return the single-line block properties
     * @see #toCode()
     * @since 0.0.4
     */
    public @NotNull String toJsonCode() {
        return formatCode(false);
    }

    private @NotNull String formatCode(boolean pretty) {
        var copied = copy();
        StringBuilder code = new StringBuilder();
        code.append('{');
        boolean firstIdentifier = true;
        for (Identifier identifier : copied.getIdentifiers()) {
            if (identifier == null) continue;
            if (!firstIdentifier) code.append(',');
            firstIdentifier = false;
            if (pretty) code.append('\n').append("    ");
            appendJsonString(code, identifier.toString());
            code.append(pretty ? " : " : ":");
            appendGroup(code, copied, identifier, pretty);
        }
        if (pretty && !firstIdentifier) code.append('\n');
        code.append('}');
        return code.toString();
    }

    private static void appendGroup(@NotNull StringBuilder code,
                                    @NotNull BlockProperties copied,
                                    Identifier identifier, boolean pretty
    ) {
        code.append('{');
        boolean firstKey = true;
        for (String key : copied.keys(identifier)) {
            if (key == null) continue;
            if (!firstKey) code.append(',');
            firstKey = false;
            if (pretty) code.append('\n').append("        ");
            appendJsonString(code, key);
            code.append(pretty ? " : " : ":");
            Properties properties = copied.get(identifier, key);
            if (properties == null) {
                code.append("null");
            } else {
                appendValue(code, properties);
            }
        }
        if (pretty && !firstKey) code.append('\n').append("    ");
        code.append('}');
    }

    private static void appendValue(StringBuilder code, @NotNull Properties properties)
    {
        switch (properties.getPropertiesType()) {
            case Int -> code.append(properties.getAsInt());
            case Float -> {
                float value = properties.getAsFloat();
                if (!Float.isFinite(value)) {
                    throw new IllegalArgumentException("Non-finite float cannot be represented as JSON!");
                }
                code.append(value);
            }
            case Bool -> code.append(properties.getAsBool());
            case String -> appendJsonString(code, properties.getAsString());
        }
    }

    private static void appendJsonString(@NotNull StringBuilder code, @NotNull String value)
    {
        code.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> code.append("\\\"");
                case '\\' -> code.append("\\\\");
                case '\b' -> code.append("\\b");
                case '\f' -> code.append("\\f");
                case '\n' -> code.append("\\n");
                case '\r' -> code.append("\\r");
                case '\t' -> code.append("\\t");
                default -> {
                    if (c < 0x20) {
                        code.append(String.format("\\u%04x", (int) c));
                    } else {
                        code.append(c);
                    }
                }
            }
        }
        code.append('"');
    }

    // ========================= RRR =========================


    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        BlockProperties that = (BlockProperties) object;
        return Objects.equals(isLockout(), that.isLockout()) && Objects.equals(getSheet(), that.getSheet()) && Objects.equals(writeLock, that.writeLock);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isLockout(), getSheet(), writeLock);
    }

    @Override
    public String toString() {
        return "BlockProperties{" + "lockout=" + isLockout() + ", code=" + toJsonCode() + '}';
    }

    /**
     * <h2>loadFromFile</h2>
     *
     * <p>
     *     Loads block properties from the resource
     *     {@code data/<namespace>/block/properties/<path>.json} of the given identifier.
     *     <br>
     *     The top-level value must be a JSON object. Each group must also be a JSON object,
     *     and each property value must be a boolean, an integer, a float or a string.
     *     <br>
     *     Arrays, objects and {@code null} as property values are rejected.
     *     <br>
     *     If the resource cannot be read, is malformed or does not match the required
     *     structure, the supplied default configuration is returned unchanged.
     * </p>
     *
     * @param identifier the block identifier, for example {@code jbge:air}, cannot be {@code null}
     * @param defaultConfig the configuration returned when loading fails, cannot be {@code null}
     * @return the loaded and locked configuration, or {@code defaultConfig} when loading fails
     * @throws NullPointerException if {@code identifier} or {@code defaultConfig} is {@code null}
     * @see #loadFromFile(Identifier)
     * @since 0.0.4
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public static @NotNull BlockProperties loadFromFile(Identifier identifier, BlockProperties defaultConfig) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (defaultConfig == null) {
            throw new NullPointerException("defaultConfig is null!");
        }
        String resource = "/data/" + identifier.id() + "/block/properties/" + identifier.path() + ".json";
        try (InputStream input = BlockProperties.class.getResourceAsStream(resource)) {
            if (input == null) {
                return defaultConfig;
            }
            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return defaultConfig;
            }
            return readProperties(root.getAsJsonObject());
        } catch (IOException | RuntimeException exception) {
            return defaultConfig;
        }
    }

    /**
     * <h2>loadFromFile</h2>
     *
     * <p>
     *     Loads block properties from the resource of the given identifier.
     *     <br>
     *     If loading fails, the regular block properties are returned.
     * </p>
     *
     * @param identifier the block identifier, for example {@code jbge:air}, cannot be {@code null}
     * @return the loaded and locked configuration, or the regular block properties when loading fails
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @see #loadFromFile(Identifier, BlockProperties)
     * @see #getRegularBlockProperties()
     * @since 0.0.4
     */
    @Contract("null -> fail")
    public static @NotNull BlockProperties loadFromFile(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        return loadFromFile(identifier,getRegularBlockProperties());
    }

    private static @NotNull BlockProperties readProperties(@NotNull JsonObject root) {
        BlockProperties properties = new BlockProperties();
        for (Map.Entry<String, JsonElement> groupEntry : root.entrySet()) {
            Identifier identifier = readIdentifier(groupEntry.getKey());
            if (!groupEntry.getValue().isJsonObject()) {
                throw new IllegalArgumentException("Property group must be a JSON object: " + groupEntry.getKey());
            }
            for (Map.Entry<String, JsonElement> property : groupEntry.getValue().getAsJsonObject().entrySet()) {
                if (!property.getValue().isJsonPrimitive()) {
                    throw new IllegalArgumentException("Property value must be a JSON primitive: " + property.getKey());
                }
                properties.put(identifier, property.getKey(), readProperty(property.getValue().getAsJsonPrimitive()));
            }
        }
        properties.lockout();
        return properties;
    }

    private static @NotNull Identifier readIdentifier(@NotNull String value) {
        int separator = value.indexOf(Identifier.DEFAULT_SEPARATOR);
        if (separator <= 0 || separator == value.length() - 1) {
            throw new IllegalArgumentException("Invalid property group identifier: " + value);
        }
        return Identifier.withNamespace(value.substring(0, separator), value.substring(separator + 1));
    }

    private static @NotNull Properties readProperty(@NotNull JsonPrimitive primitive) {
        if (primitive.isBoolean()) {
            return Properties.bool(primitive.getAsBoolean());
        }
        if (primitive.isString()) {
            return Properties.string(primitive.getAsString());
        }
        if (!primitive.isNumber()) {
            throw new IllegalArgumentException("Unsupported property value: " + primitive);
        }
        String raw = primitive.getAsString();
        if (raw.indexOf('.') >= 0 || raw.indexOf('e') >= 0 || raw.indexOf('E') >= 0) {
            float value = Float.parseFloat(raw);
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Float property is out of range: " + raw);
            }
            return Properties.floating(value);
        }
        return Properties.integer(Integer.parseInt(raw));
    }

    public static @NotNull BlockProperties getRegularBlockProperties() {
        BlockProperties properties = BlockProperties.of();
        // 常规方块属性，按照完整方块来的
        var name = "regular_block_properties";
        var identifier = Identifier.withDefaultNamespace(name);
        // 可替换的
        properties.put(identifier,"replaceable",false);
        // 透明的
        properties.put(identifier,"transparent",false);
        // 可碰撞的
        properties.put(identifier,"collidable",true);
        // 完整的
        properties.put(identifier,"complete",true);
        properties.lockout();
        return properties;
    }

    @Contract(" -> new")
    public static @NotNull BlockProperties of() {
        return new BlockProperties();
    }

    public static @NotNull BlockProperties lockoutOf() {
        var bp = of();
        bp.lockout();
        return bp;
    }

}
