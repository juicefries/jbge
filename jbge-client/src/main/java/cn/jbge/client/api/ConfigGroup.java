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

package cn.jbge.client.api;

import cn.jbge.api.Lockable;
import cn.jbge.api.Registrable;
import cn.jbge.client.launcher.RuntimeContext;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import cn.jbge.api.Identifier;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Copyable;
import io.github.juicefries.fct.util.Lock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * <h2>Configure array group.</h2>
 *
 * <p>
 *     Used for reading and writing configurations while running.
 *     <br>
 *     The configuration is uniformly stored in {@code config.json} during use.
 *     <br>
 *     The specific grouping is distinguished by concatenating using {@link Identifier}'s {@code toString} method.
 *     <br>
 *     It is more recommended to write your own configuration storage, as using this class is relatively troublesome.
 * </p>
 *
 * @since 0.0.3
 * @version 1.0
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @see ConfigGroup.Block
 * @see ConfigGroup.Value
 * @see ConfigGroup.ValueType
 * @see Identifier
 */
public final class ConfigGroup implements Registrable<ConfigGroup> {

    private static final Logger log = LogManager.getLogger(ConfigGroup.class);

    private static final Gson FILE_GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final Lock CONFIG_FILE_OPERATION_LOCK = Lock.build(ConfigGroup.class,"ConfigFileOperationLock");

    /**
     * Suggested name for the intended template.
     * @since 0.0.3
     * @see Block
     */
    public final static String EXPECTED_TEMPLATE = "ExpectedTemplate";

    /**
     * Recommended name for the read cache.
     * @since 0.0.3
     * @see Block
     */
    public final static String READ_CACHE = "ReadCache";

    /**
     * Recommended name for the modification cache.
     * @since 0.0.3
     * @see Block
     */
    public final static String MODIFY_CACHE = "ModifyCache";

    /**
     * Configuration file name.
     * @since 0.0.3
     */
    public final static String CONFIG_GROUP_FILE_NAME = "config";

    /**
     * Configure classification identifier.
     * @since 0.0.3
     * @see Identifier
     */
    public final Identifier identifier;

    /**
     * Stored expected template.
     * @since 0.0.3
     * @see Block
     */
    public final Block expectedTemplate;

    /**
     * Cache read from file.
     * @since 0.0.3
     * @see Block
     */
    Block readCache;

    /**
     * Cache for modifying and writing files.
     * @since 0.0.3
     * @see Block
     */
    Block modifyCache;

    /**
     * Construct a configuration group.
     *
     * <p>
     *     Used to construct a configuration group,
     *     <br>
     *     which can be used even without writing to the registry,
     *     <br>
     *     but I still recommend saving it in.
     * </p>
     *
     * @param identifier Category path identifier.
     * @param expectedTemplate Expected template.
     * @throws NullPointerException The passed parameter cannot be a {@code nullptr}.
     * @throws IllegalStateException The incoming expected template cannot be unlocked.
     * @see Identifier
     * @see ConfigGroup.Block
     */
    public ConfigGroup(Identifier identifier,Block expectedTemplate) throws NullPointerException, IllegalStateException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (expectedTemplate == null) {
            throw new NullPointerException("Expected Template is null!");
        }
        if (!expectedTemplate.isLockout()) {
            throw new IllegalStateException("The incoming expected template is not locked!");
        }
        if (!Objects.equals(expectedTemplate.name, EXPECTED_TEMPLATE)) {
            log.warn("The passed expected template name not matching the regular name may cause ambiguity.");
        }
        this.identifier = identifier;
        this.expectedTemplate = expectedTemplate;
        this.modifyCache = expectedTemplate;
    }

    /**
     * Get the path identifier.
     * @return Returns the path identifier of itself.
     * @see Identifier
     * @since 0.0.3
     */
    @Override
    public @NotNull Identifier getIdentifier() {
        return identifier;
    }

    @Override
    public ConfigGroup oneself() {
        return this;
    }

    @Override
    public ConfigGroup quote() {
        return this;
    }

    public Block getExpectedTemplate() {
        return expectedTemplate;
    }

    public @Nullable Block getReadCache() {
        Block readCache = this.readCache;
        if (readCache == null) {
            return null;
        }
        if (!readCache.isLockout()) {
            readCache.lockout();
        }
        return readCache;
    }

    public Block syncFromField() {
        Block mcb = Objects.requireNonNullElseGet(modifyCache.copy(), Block::buildModifyCacheBlock);

        if (readCache != null) {
            mcb.putAll(readCache);
        }

        modifyCache = mcb;
        return modifyCache;
    }

    public @NonNull Block syncFromFile() throws IOException {
        Block mcb = Objects.requireNonNullElseGet(modifyCache.copy(), Block::buildModifyCacheBlock);
        mcb.putAll(read());
        modifyCache = mcb;
        return mcb;
    }

    public void setModifyCache(Block modifyCache) {
        if (modifyCache == null) {
            throw new NullPointerException("modifyCache is null!");
        }
        modifyCache.checkNotLocked();
        this.modifyCache = modifyCache;
    }

    @ApiSign.ReadOnly(since = "0.0.3")
    @ApiSign.AIGenerated(since = "0.0.3")
    public @NonNull Block read() throws IOException {
        // 拼接路径
        String homePath = RuntimeContext.getHomePath();
        String fileName = "%s.json".formatted(CONFIG_GROUP_FILE_NAME);
        Path file = Path.of(homePath, fileName);

        synchronized (CONFIG_FILE_OPERATION_LOCK) {
            JsonObject root = readJsonFile(file);

            String key = identifier.toString();
            JsonElement element = root.get(key);
            JsonObject config;
            if (element != null && element.isJsonObject()) {
                config = element.getAsJsonObject();
            } else {
                config = null;
            }

            Block result = Block.buildReadCacheBlock();
            if (config == null) {
                // 没有这个块,直接用模板并写回
                result.putAll(getExpectedTemplate());
                var parsed = JsonParser.parseString(result.toCode());
                root.add(key, parsed);
                writeJsonFile(file, root);
            } else {
                Block block = mergeBlock(getExpectedTemplate(),config);
                result.putAll(block);
            }

            result.lockout();
            readCache = result;
            return result;
        }
    }

    public Block write() throws IOException {
        // 拼接路径
        String homePath = RuntimeContext.getHomePath();
        String fileName = "%s.json".formatted(CONFIG_GROUP_FILE_NAME);
        Path file = Path.of(homePath, fileName);

        synchronized (CONFIG_FILE_OPERATION_LOCK) {
            Block write;
            if (modifyCache == null) {
                write = expectedTemplate.copy();
            } else {
                write = modifyCache.copy();
            }
            write.lockout();

            // 把这份副本写进对应配置段，其他配置段保持不变，本段里多出来的键保留
            JsonObject root = readJsonFile(file);
            JsonElement written = JsonParser.parseString(write.toCode());
            JsonObject section = written.getAsJsonObject();
            String key = identifier.toString();
            JsonElement existing = root.get(key);
            if (existing != null && existing.isJsonObject()) {
                preserveExtraKeys(section, existing.getAsJsonObject());
            }
            root.add(key, section);
            writeJsonFile(file, root);

            // 文件已写入，这份副本就是当前读到的最新配置
            readCache = write;
            return write;
        }
    }

    private static JsonObject readJsonFile(Path file) throws IOException {
        if (!Files.exists(file)) {
            return new JsonObject();
        }
        JsonElement parsed = JsonParser.parseString(Files.readString(file));
        return parsed.isJsonObject() ? parsed.getAsJsonObject() : new JsonObject();
    }

    private static void writeJsonFile(Path file, JsonObject root) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.writeString(file, FILE_GSON.toJson(root));
    }

    /**
     * 用写入内容更新配置段时保留原有段里多余的键；同名键冲突时以写入内容为准。
     * 两边都是对象时递归处理，使嵌套块里的多余键也能保留。
     */
    private static void preserveExtraKeys(JsonObject written, JsonObject existing) {
        for (Map.Entry<String, JsonElement> entry : existing.entrySet()) {
            String key = entry.getKey();
            JsonElement writtenValue = written.get(key);
            if (writtenValue == null) {
                // 写入内容里没有这个键，原样保留
                written.add(key, entry.getValue());
                continue;
            }

            JsonElement existingValue = entry.getValue();
            if (writtenValue.isJsonObject() && existingValue.isJsonObject()) {
                preserveExtraKeys(writtenValue.getAsJsonObject(), existingValue.getAsJsonObject());
            }
            // 同名键冲突时以写入值为准
        }
    }

    // 按预期模板合并配置：少了补、类型不对改、多了跳过、数组跳过
    private static Block mergeBlock(Block template, JsonObject config) {
        Block result = Block.build(template.name);
        template.forEach(value -> {
            JsonElement jsonElement = config.get(value.name);
            Value merge = checkAndMerge(value,jsonElement);
            result.put(merge);
        });
        result.lockout();
        return result;
    }

    private static Value checkAndMerge(Value value,JsonElement configValue) {
        if (value == null) {
            return Value.nullptr("null");
        }
        // 模板值是块则递归合并,配置也必须是对象否则复用模板块
        if (value.value instanceof Block block) {
            // 配置值为null则直接返回
            if (configValue == null) {
                return Value.block(value.name, block);
            }

            // 配置值不为JsonObject也返回
            if (!configValue.isJsonObject()) {
                return Value.block(value.name, block);
            }

            // 转对象
            JsonObject jsonObject = configValue.getAsJsonObject();
            // 合并块
            Block result = mergeBlock(block, jsonObject);
            // 包装成块
            return Value.block(value.name, result);
        }

        // 缩成一行太长和还得拖动滚动条，这里直接多个if判断
        if (configValue == null) {
            return value;
        }

        if (configValue.isJsonArray()) {
            return value;
        }

        if (!configValue.isJsonPrimitive()) {
            return value;
        }

        // 转对象
        JsonPrimitive primitive = configValue.getAsJsonPrimitive();

        // 转字符串
        if (value.value instanceof String && primitive.isString()) {
            return Value.string(value.name, primitive.getAsString());
        }

        // 转bool
        if (value.value instanceof Boolean && primitive.isBoolean()) {
            return Value.bool(value.name, primitive.getAsBoolean());
        }

        // 转number
        if (value.value instanceof Number number && primitive.isNumber()) {
            Number finalNumber = coerceNumber(number,primitive);
            return Value.number(value.name, finalNumber);
        }

        // 类型不匹配或 null 或未知则用模板默认
        return value;
    }

    // 按模板的数值类型还原配置里的数字
    private static Number coerceNumber(Number template, JsonPrimitive primitive) {
        return switch (template) {
            case Integer _ -> primitive.getAsInt();
            case Long _ -> primitive.getAsLong();
            case Double _ -> primitive.getAsDouble();
            case Float _ -> primitive.getAsFloat();
            case null, default -> primitive.getAsNumber();
        };
    }

    /**
     * <h2>Config Value</h2>
     *
     * <p>
     *     A single named configuration value.
     *     <br>
     *     A value carries a {@link #getName() name}, a {@link #getType() type}
     *     and a {@link #getValue() raw value}. Instances are immutable and are
     *     created through the static factories.
     * </p>
     *
     * @author juicefries
     * @since 0.0.3
     * @version 0.0.3
     * @see ValueType
     * @see #type(String, Object)
     */
    @ApiSign.ReadOnly(since = "0.0.3")
    public final static class Value {

        /**
         * The name of this value.
         * @since 0.0.3
         */
        public final String name;

        /**
         * The type of this value.
         * @since 0.0.3
         */
        public final ValueType type;


        /**
         * The raw value of this value.
         * @since 0.0.3
         */
        public final Object value;

        /**
         * Creates a value.
         *
         * <p>
         *     The raw value may be {@code null} or a {@link String}, {@link Number},
         *     {@link Boolean} or {@link Block}; anything else is rejected.
         * </p>
         *
         * @param name the name.
         * @param type the type.
         * @param value the raw value.
         * @throws NullPointerException if {@code name} or {@code type} is null.
         * @throws IllegalArgumentException if {@code value} is an unsupported type.
         * @throws IllegalStateException An exception will be thrown if the written block is not locked.
         * @since 0.0.3
         */
        private Value(String name,ValueType type,Object value) throws NullPointerException,IllegalArgumentException,IllegalStateException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            // 赋值名称和类型
            this.name = name;
            this.type = Objects.requireNonNullElse(type,ValueType.Null);
            // 匹配值类型
            switch (value) {
                case null -> this.value = null;
                case String string -> this.value = string;
                case Number number -> this.value = number;
                case Boolean bool -> this.value = bool;
                case Block block -> {
                    if (!block.isLockout()) {
                        throw new IllegalStateException("The written block is not locked!");
                    }
                    this.value = block;
                }
                default -> throw new IllegalArgumentException("Unsupported type!");
            }
            checkTypeAndValueMatch(type, value);
        }

        private static void checkTypeAndValueMatch(ValueType type,Object value) throws IllegalArgumentException {
            ValueType targetType = Objects.requireNonNullElse(type,ValueType.Null);

            boolean match = switch (targetType) {
                case Number -> value instanceof Number;
                case Bool -> value instanceof Boolean;
                case String -> value instanceof String;
                case Block -> value instanceof Block;
                case Null -> value == null;
            };

            if (!match) {
                throw new IllegalArgumentException("Type " + targetType + " does not match the value!");
            }
        }

        /**
         * Returns the raw value of this value.
         *
         * @return the raw value.
         * @since 0.0.3
         */
        public Object getValue() {
            return value;
        }

        /**
         * Returns the name of this value.
         *
         * @return the name.
         * @since 0.0.3
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the type of this value.
         *
         * @return the type.
         * @since 0.0.3
         */
        public ValueType getType() {
            return type;
        }

        /**
         * Creates a numeric value.
         *
         * @param name the name.
         * @param number the numeric value.
         * @return a new numeric value.
         * @throws NullPointerException if {@code name} or {@code number} is null.
         * @since 0.0.3
         */
        @Contract("null, _ -> fail; !null, null -> fail; !null, !null -> new")
        public static @NonNull Value number(String name, Number number) throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            if (number == null) {
                throw new NullPointerException("number is null!");
            }
            return new Value(name,ValueType.Number,number);
        }

        /**
         * Creates a boolean value.
         *
         * @param name the name.
         * @param bool the boolean value.
         * @return a new boolean value.
         * @throws NullPointerException if {@code name} is null.
         * @since 0.0.3
         */
        @Contract("null, _ -> fail; !null, _ -> new")
        public static @NonNull Value bool(String name, boolean bool) throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            return new Value(name,ValueType.Bool,bool);
        }

        /**
         * Creates a string value.
         *
         * @param name the name.
         * @param string the string value.
         * @return a new string value.
         * @throws NullPointerException if {@code name} or {@code string} is null.
         * @since 0.0.3
         */
        @Contract("null, _ -> fail; !null, null -> fail; !null, !null -> new")
        public static @NonNull Value string(String name, String string) throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            if (string == null) {
                throw new NullPointerException("string is null!");
            }

            return new Value(name,ValueType.String,string);
        }

        /**
         * Creates a nested block value.
         *
         * @param name the name.
         * @param value the nested block.
         * @return a new block value.
         * @throws NullPointerException if {@code name} or {@code value} is null.
         * @throws IllegalStateException An exception will be thrown if the written block is not locked.
         * @since 0.0.3
         */
        @Contract("null, _ -> fail; !null, null -> fail; !null, !null -> new")
        public static @NonNull Value block(String name, Block value) throws NullPointerException,IllegalStateException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            if (value == null) {
                throw new NullPointerException("block is null!");
            }
            if (!value.isLockout()) {
                throw new IllegalStateException("The written block is not locked!");
            }
            return new Value(name,ValueType.Block,value);
        }

        /**
         * Creates a null value.
         *
         * @param name the name.
         * @return a new null value.
         * @throws NullPointerException if {@code name} is null.
         * @since 0.0.3
         */
        @Contract("null -> fail; !null -> new")
        public static @NonNull Value nullptr(String name)  throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            return new Value(name,ValueType.Null,null);
        }

        /**
         * Creates a value whose type is inferred from the given raw value.
         *
         * <p>
         *     A {@code null} raw value produces a null value.
         * </p>
         *
         * @param name the name.
         * @param type the raw value.
         * @return a new value of the matching type.
         * @throws NullPointerException if {@code name} is null.
         * @throws IllegalArgumentException if {@code type} is an unsupported type.
         * @since 0.0.3
         */
        public static Value type(String name,Object type) throws NullPointerException,IllegalArgumentException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            return switch (type) {
                case null -> nullptr(name);
                case Number number -> number(name, number);
                case Boolean bool -> bool(name, bool);
                case String string -> string(name, string);
                case Block block -> block(name, block);
                default -> throw new IllegalArgumentException("Unsupported type!");
            };
        }

    }

    /**
     * <h2>Config Block</h2>
     *
     * <p>
     *     A named holder of configuration values.
     *     <br>
     *     Values are added through the {@code put} methods and read through
     *     {@link #get(String)}. Once {@link #lockout()} is called, no further values
     *     can be added or removed.
     * </p>
     *
     * @author juicefries
     * @since 0.0.3
     * @version 0.0.3
     * @see Value
     */
    @ApiSign.ReadOnly(since = "0.0.3")
    public final static class Block implements Lockable, Copyable {

        /**
         * The name of this block.
         * @since 0.0.3
         */
        public final String name;

        /**
         * The values of this block, keyed by name.
         * @since 0.0.3
         */
        private final Map<String,Object> map = new LinkedHashMap<>();

        /**
         * Whether this block is locked.
         * @since 0.0.3
         */
        private final AtomicBoolean lockout = new AtomicBoolean(false);

        /**
         * Creates a block.
         *
         * @param name the name.
         * @since 0.0.3
         * @throws NullPointerException The name cannot be null.
         */
        public Block(String name) throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }

            this.name = name;
        }

        /**
         * Construct an unnamed block.
         * @since 0.0.3
         * @see #Block(String)
         * @deprecated This method is only recommended for temporary placeholders.
         */
        @Deprecated(since = "0.0.3")
        public Block() {
            this("UntitledBlock");
        }

        /**
         * Build a block.
         * @param name The name of the block.
         * @return Return a block that has been created.
         * @throws NullPointerException The name cannot be {@code null}.
         * @since 0.0.3
         * @deprecated It is more recommended to use a constructor.
         * @see Block#Block(String)
         */
        @Deprecated(since = "0.0.3")
        @Contract("null -> fail; !null -> new")
        public static @NonNull Block build(String name) throws NullPointerException {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            return new Block(name);
        }

        /**
         * Construct an unnamed block.
         * @return Return a created block.
         * @since 0.0.3
         * @see Block#Block()
         */
        @Contract(" -> new")
        public static @NonNull Block build() {
            return new Block();
        }

        /**
         * Build a cache block for reading from files.
         * @return Return a built block.
         * @since 0.0.3
         * @see ConfigGroup#READ_CACHE
         */
        public static @NonNull Block buildReadCacheBlock() {
            return build(READ_CACHE);
        }

        /**
         * Build a block to be used as a modification cache.
         * @return Return a built block.
         * @since 0.0.3
         * @see ConfigGroup#MODIFY_CACHE
         */
        public static @NonNull Block buildModifyCacheBlock() {
            return build(MODIFY_CACHE);
        }

        /**
         * Build a block to be used as a template.
         * @return Return a built block.
         * @since 0.0.3
         * @see ConfigGroup#EXPECTED_TEMPLATE
         */
        public static @NonNull Block buildExpectedTemplateBlock() {
            return build(EXPECTED_TEMPLATE);
        }

        /**
         * Returns the name of this block.
         *
         * @return the name.
         * @since 0.0.3
         */
        public String getName() {
            return name;
        }

        /**
         * Locks this block so that no further values can be added or removed.
         *
         * @since 0.0.3
         * @see #checkLockout()
         */
        @Override
        public void lockout() {
            lockout.compareAndSet(false,true);
        }

        /**
         * Returns whether this block is locked.
         *
         * @return {@code true} when this block is locked, otherwise {@code false}.
         * @since 0.0.3
         */
        @Override
        public boolean isLockout() {
            return lockout.get();
        }

        /**
         * Throws when this block is locked.
         *
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        @Override
        public void checkLockout() throws IllegalStateException {
            if (isLockout()) {
                throw new IllegalStateException("The current configuration is already locked!");
            }
        }

        @Override
        public void checkNotLocked() {
            if (!isLockout()) {
                throw new IllegalStateException("The current block is not locked!");
            }
        }

        @Override
        public @NonNull Block copy() {
            Block block = new Block(name);
            forEach(value -> {
                if (value.getValue() instanceof Block nested) {
                    Block copied = nested.copy();
                    copied.lockout();
                    block.put(copied);
                } else {
                    block.put(value);
                }
            });
            return block;
        }

        /**
         * Adds a value to this block, keyed by its name.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param value the value to add.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code value} is null.
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        public Value put(Value value) throws IllegalStateException,IllegalArgumentException,NullPointerException {
            checkLockout();
            if (value == null) {
                throw new NullPointerException("value is null!");
            }
            String key = value.getName();

            Object old = map.put(key,value.getValue());
            return Value.type(key,old);
        }

        /**
         * Adds a numeric value to this block.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param key the name.
         * @param number the numeric value.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code key} or {@code number} is null.
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        public Value put(String key,Number number) throws IllegalStateException, NullPointerException {
            checkLockout();
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            if (number == null) {
                throw new NullPointerException("number is null!");
            }
            return put(Value.number(key, number));
        }

        /**
         * Adds a boolean value to this block.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param key the name.
         * @param bool the boolean value.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code key} is null.
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        public Value put(String key,boolean bool) throws IllegalStateException, IllegalArgumentException, NullPointerException {
            checkLockout();
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            return put(Value.bool(key, bool));
        }

        /**
         * Adds a string value to this block.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param key the name.
         * @param string the string value.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code key} or {@code string} is null.
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        public Value put(String key,String string) throws IllegalStateException, NullPointerException {
            checkLockout();
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            if (string == null) {
                throw new NullPointerException("string is null!");
            }
            return put(Value.string(key, string));
        }

        /**
         * Adds a nested block value to this block.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param key the name.
         * @param block the nested block.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code key} or {@code block} is null.
         * @throws IllegalStateException An exception will be thrown if the written block is not locked.
         * @since 0.0.3
         */
        @ApiSign.NotRecommended(since = "0.0.3")
        @Deprecated(since = "0.0.3")
        public Value put(String key,Block block) throws NullPointerException {
            checkLockout();
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            if (block == null) {
                throw new NullPointerException("block is null!");
            }
            if (!block.isLockout()) {
                throw new IllegalStateException("The written block is not locked!");
            }
            return put(Value.block(key, block));
        }

        /**
         * Adds a nested block value to this block.
         *
         * <p>
         *     Returns the previous value under the same name, or a null value when absent.
         * </p>
         *
         * @param block the nested block.
         * @return the previous value under the same name, or a null value when absent.
         * @throws NullPointerException if {@code block} is null.
         * @throws IllegalStateException An exception will be thrown if the written block is not locked.
         * @since 0.0.3
         */
        public Value put(Block block) throws NullPointerException,IllegalStateException {
            checkLockout();
            if (block == null) {
                throw new NullPointerException("block is null!");
            }
            if (!block.isLockout()) {
                throw new IllegalStateException("The written block is not locked!");
            }
            return put(block.name,block);
        }

        /**
         * Adds a null value to this block.
         *
         * @param key the name.
         * @return the previous value under the same name, or a null value when absent.
         * @since 0.0.3
         */
        @ApiSign.NotRecommended(since = "0.0.3")
        public Value put(String key) {
            checkLockout();
            return put(Value.nullptr(key));
        }

        public void putAll(Block block) {
            checkLockout();
            if (block == null) {
                throw new NullPointerException("block is null!");
            }

            Block copied = block.copy();
            copied.lockout();
            copied.forEach(val -> {
                if (val.value instanceof Block nested) {
                    Block copy = nested.copy();
                    copy.lockout();
                    this.put(copy);
                } else {
                    this.put(val);
                }
            });
        }

        /**
         * Returns whether this block contains a value under the given name.
         *
         * @param key the name.
         * @return {@code true} when a value under this name exists, otherwise {@code false}.
         * @throws NullPointerException if {@code key} is null.
         * @since 0.0.3
         */
        public boolean containsKey(String key) throws NullPointerException {
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            return map.containsKey(key);
        }

        /**
         * Removes every value from this block.
         *
         * @throws IllegalStateException when this block is locked.
         * @since 0.0.3
         */
        public void clear() throws IllegalStateException {
            checkLockout();
            map.clear();
        }

        /**
         * Returns a read-only view of the names in this block.
         *
         * @return a read-only set of names.
         * @since 0.0.3
         */
        @ApiSign.ReadOnly(since = "0.0.3")
        public @NonNull @Unmodifiable Set<String> keySet() {
            return Set.copyOf(map.keySet());
        }

        /**
         * Returns the number of values in this block.
         *
         * @return the number of values.
         * @since 0.0.3
         */
        public int size() {
            return map.size();
        }

        /**
         * Returns the value under the given name, or a null value when absent.
         *
         * @param key the name.
         * @return the value under this name, or a null value when absent.
         * @throws NullPointerException if {@code key} is null.
         * @since 0.0.3
         */
        public Value get(String key) throws NullPointerException {
            if (key == null) {
                throw new NullPointerException("key is null!");
            }
            if (!containsKey(key)) {
                return Value.nullptr(key);
            }
            return Value.type(key,map.get(key));
        }

        /**
         * Performs the given action on every value in this block.
         *
         * @param consumer the action to perform.
         * @since 0.0.3
         * @throws NullPointerException consumer cannot be null.
         */
        public void forEach(Consumer<Value> consumer) {
            if (consumer == null) {
                throw new NullPointerException("consumer is null!");
            }

            for (String key : keySet()) {
                if (key == null) continue;
                consumer.accept(get(key));
            }
        }

        private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

        /**
         * Returns this block as a JSON object string.
         *
         * <p>
         *     Keys and string values are quoted and escaped; numbers, booleans and
         *     {@code null} are written literally;
         *     nested blocks are written recursively.
         * </p>
         *
         * @return the JSON representation of this block.
         * @since 0.0.3
         */
        public String toCode() {
            return GSON.toJson(toPlain(this));
        }

        // 递归把 Block 拍平成 Map，便于 Gson 序列化
        private static Object toPlain(Object value) {
            if (value instanceof Block block) {
                Map<String, Object> result = new LinkedHashMap<>();
                for (Map.Entry<String, Object> entry : block.map.entrySet()) {
                    result.put(entry.getKey(), toPlain(entry.getValue()));
                }
                return result;
            }
            return value;
        }

        /**
         * Returns the string form of this block, such as {@code Block[name=...,values=...]}.
         *
         * @return the string form.
         */
        @Override
        public String toString() {
            return getClass().getCanonicalName() + "[name=" + name + ",values=" + map + "]";
        }

        /**
         * Compares this block with another object for equality.
         *
         * <p>
         *     Two blocks are equal when they have the same name and the same values.
         * </p>
         *
         * @param object the object to compare with.
         * @return {@code true} when the object is a {@code Block} with the same name and values,
         *         otherwise {@code false}.
         */
        @Override
        @Contract(value = "null -> false", pure = true)
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof Block block)) return false;
            return Objects.equals(name, block.name) && Objects.equals(map, block.map);
        }

        /**
         * Computes the hash code from the name and values.
         *
         * @return the hash code.
         */
        @Override
        public int hashCode() {
            return Objects.hash(name, map);
        }

    }

    /**
     * <h2>Config Value Type</h2>
     *
     * <p>
     *     The type of {@link Value}.
     * </p>
     *
     * @author juicefries
     * @since 0.0.3
     * @version 0.0.3
     * @see Value
     */
    public enum ValueType {

        /**
         * A numeric value, stored as a {@link Number}.
         *
         * @since 0.0.3
         */
        Number(java.lang.Number.class),

        /**
         * A boolean value, stored as a {@link Boolean}.
         *
         * @since 0.0.3
         */
        Bool(Boolean.class),

        /**
         * A string value, stored as a {@link String}.
         *
         * @since 0.0.3
         */
        String(java.lang.String.class),

        /**
         * A nested block value, stored as a {@link Block}.
         *
         * @since 0.0.3
         */
        Block(Block.class),

        /**
         * A null value, stored as {@code null}.
         *
         * @since 0.0.3
         */
        Null((Class<?>) null);

        final Class<?>[] types;

        // 闲的蛋疼加的，实际没有任何用途
        ValueType(Class<?>... types) {
            this.types = types;
        }

        public Class<?>[] getTypes() {
            return types.clone();
        }

    }

}
