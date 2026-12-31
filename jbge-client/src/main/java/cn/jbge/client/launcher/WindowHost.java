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

package cn.jbge.client.launcher;

import cn.jbge.api.Identifier;
import cn.jbge.client.Client;
import cn.jbge.client.api.ConfigGroup;
import cn.jbge.client.api.Host;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.juicefries.fct.lwjgl.LwjglConfig;
import io.github.juicefries.fct.lwjgl.LwjglContainer;
import io.github.juicefries.fct.lwjgl.WindowHint;
import io.github.juicefries.fct.lwjgl.callback.Event;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public final class WindowHost extends Host {

    private static final String WINDOW_HINTS = "WINDOW_HINTS";
    private static final Logger log = LogManager.getLogger(WindowHost.class);

    public final long window;
    private final AtomicBoolean free = new AtomicBoolean(false);
    private final AtomicBoolean close = new AtomicBoolean(false);


    private WindowHost(long window,Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.window = window;
        super(identifier);
    }

    @Contract("null -> fail")
    public static @NotNull WindowHost build(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }

        LwjglConfig lwjglConfig = new LwjglConfig(true);
        lwjglConfig.setHint(WindowHint.CONTEXT_VERSION_MAJOR.set(3));
        lwjglConfig.setHint(WindowHint.CONTEXT_VERSION_MINOR.set(3));
        lwjglConfig.setHint(WindowHint.OPENGL_PROFILE.set(GLFW.GLFW_OPENGL_CORE_PROFILE));
        lwjglConfig.setHint(WindowHint.OPENGL_FORWARD_COMPAT.set(true));
        lwjglConfigAnalysis(lwjglConfig);
        long window = LwjglContainer.create(lwjglConfig);
        GLFW.glfwMakeContextCurrent(window);
        GL.createCapabilities();
        Event.bind(window);
        return new WindowHost(window,identifier);
    }

    @Override
    public Object getHandle() {
        return window;
    }

    @Override
    public Class<?> getHandleType() {
        return Long.class;
    }

    @Override
    public void free() {
        if (free.compareAndSet(false,true)) {
            LwjglContainer.free(window);
        }
    }

    @Override
    public void close() {
        close.compareAndSet(false,true);
    }

    @Override
    public boolean isFree() {
        return free.get();
    }

    @Override
    public boolean isClose() {
        return close.get();
    }

    private static void lwjglConfigAnalysis(LwjglConfig config) {
        ConfigGroup group;
        ConfigGroup windowCreationConfigGroup = Client.getWindowCreationConfigGroup();
        ConfigGroup.Block expectedTemplate = Client.createExpectedTemplate();
        if (windowCreationConfigGroup == null) {
            Identifier wcc = Identifier.withNamespace(Client.MOD_ID,"window_creation_config");
            group = new ConfigGroup(wcc,expectedTemplate);
        } else {
            group = windowCreationConfigGroup;
        }
        try {
            group.read();
        } catch (IOException e) {
            // 读取失败时 read() 不会写入 readCache，后续 read 会退回预期模板
            log.error("Failed to read the window creation configuration.", e);
        }

        applyWindowConfig(config, group);
        applyWindowHints(config, group);
    }

    // 把配置组里的窗口配置逐项写进 LwjglConfig，模板键与 LwjglConfig 的接口一一对应
    private static void applyWindowConfig(LwjglConfig config, ConfigGroup group) {
        String title = readString(group, "window", "title");
        config.setTitle(title);

        int samples = readInt(group, "window", "samples");
        WindowHint samplesHint = WindowHint.SAMPLES.set(samples);
        config.setHint(samplesHint);

        boolean centered = readBoolean(group, "window", "position", "center");
        config.setCenter(centered);

        int x = readInt(group, "window", "position", "x");
        int y = readInt(group, "window", "position", "y");
        WindowHint positionX = WindowHint.POSITION_X.set(x);
        WindowHint positionY = WindowHint.POSITION_Y.set(y);
        config.setHint(positionX);
        config.setHint(positionY);

        boolean maximized = readBoolean(group, "window", "size", "maximized");
        config.setMaximized(maximized);

        int width = readInt(group, "window", "size", "width");
        int height = readInt(group, "window", "size", "height");
        config.setSize(width, height);
    }

    // WINDOW_HINTS 是隐藏的调试配置：不在预期模板里，也不会被写回文件，读不到就当作没有
    private static void applyWindowHints(LwjglConfig config, ConfigGroup group) {
        JsonObject hints = readRawWindowHints(group);
        if (hints == null) {
            return;
        }

        for (Map.Entry<String, JsonElement> entry : hints.entrySet()) {
            String hintName = entry.getKey();
            int hintCode;
            try {
                hintCode = WindowHint.toHint(hintName);
            } catch (IllegalArgumentException e) {
                // 不认识的提示名，静默跳过
                continue;
            }

            int hintValue;
            try {
                hintValue = entry.getValue().getAsInt();
            } catch (RuntimeException e) {
                // 值无法按整数读取，静默跳过
                continue;
            }

            WindowHint hint = new WindowHint(hintCode, hintValue);
            config.setHint(hint);
        }
    }

    /**
     * 直接从配置文件读取 WINDOW_HINTS 块。
     * 它不在预期模板中，ConfigGroup.read() 合并时不会保留它，所以只能读原始 JSON。
     * 文件不存在、段不存在或块不是对象时返回 null。
     */
    private static @Nullable JsonObject readRawWindowHints(ConfigGroup group) {
        String homePath = RuntimeContext.getHomePath();
        String fileName = "%s.json".formatted(ConfigGroup.CONFIG_GROUP_FILE_NAME);
        Path file = Path.of(homePath, fileName);

        try {
            if (!Files.exists(file)) {
                return null;
            }

            JsonElement root = JsonParser.parseString(Files.readString(file));
            if (!root.isJsonObject()) {
                return null;
            }

            String key = group.getIdentifier().toString();
            JsonElement section = root.getAsJsonObject().get(key);
            if (section == null || !section.isJsonObject()) {
                return null;
            }

            JsonElement hints = section.getAsJsonObject().get(WINDOW_HINTS);
            if (hints == null || !hints.isJsonObject()) {
                return null;
            }

            return hints.getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            // 隐藏配置只用于调试，读取失败静默忽略
            return null;
        }
    }

    /**
     * 按路径读取配置值：每段是块名，最后一段是值名。
     * 读取失败（readCache 为空）时退回预期模板，保证调用方拿到完整配置。
     */
    private static ConfigGroup.Value read(ConfigGroup group, String... path) {
        if (path.length == 0) {
            throw new IllegalArgumentException("Configuration path is empty!");
        }

        ConfigGroup.Block readCache = group.getReadCache();
        ConfigGroup.Block current;
        if (readCache == null) {
            current = group.getExpectedTemplate();
        } else {
            current = readCache;
        }

        for (int i = 0; i < path.length - 1; i++) {
            String name = path[i];
            ConfigGroup.Value value = current.get(name);
            if (!(value.getValue() instanceof ConfigGroup.Block nested)) {
                throw new IllegalStateException("Not a block at " + String.join(".", path));
            }
            current = nested;
        }

        return current.get(path[path.length - 1]);
    }

    private static String readString(ConfigGroup group, String... path) {
        ConfigGroup.Value value = read(group, path);
        if (!(value.getValue() instanceof String string)) {
            throw new IllegalStateException("Not a string at " + String.join(".", path));
        }
        return string;
    }

    private static int readInt(ConfigGroup group, String... path) {
        ConfigGroup.Value value = read(group, path);
        if (!(value.getValue() instanceof Number number)) {
            throw new IllegalStateException("Not a number at " + String.join(".", path));
        }
        return number.intValue();
    }

    private static boolean readBoolean(ConfigGroup group, String... path) {
        ConfigGroup.Value value = read(group, path);
        if (!(value.getValue() instanceof Boolean bool)) {
            throw new IllegalStateException("Not a boolean at " + String.join(".", path));
        }
        return bool;
    }

    public static WindowHost check(Host host) {
        if (host == null) {
            throw new NullPointerException("host is null!");
        }
        if (!(host instanceof WindowHost windowHost)) {
            throw new IllegalArgumentException("Wrong host!");
        }
        return windowHost;
    }

}
