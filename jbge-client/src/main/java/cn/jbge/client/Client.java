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

package cn.jbge.client;


import cn.jbge.api.ClientModInitializer;
import cn.jbge.api.Identifier;
import cn.jbge.api.ModEntry;
import cn.jbge.client.api.ClientRegistries;
import cn.jbge.client.api.ConfigGroup;
import cn.jbge.client.api.ConfigGroup.Block;
import cn.jbge.client.api.Function;
import cn.jbge.client.event.ClientEvent;
import cn.jbge.client.event.Publisher;
import cn.jbge.client.event.Subscriber;
import cn.jbge.client.launcher.WindowHost;
import io.github.juicefries.fct.lwjgl.callback.CallbackContainer;
import io.github.juicefries.fct.lwjgl.callback.Event;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Uninitialized;
import io.github.juicefries.fct.util.Lock;
import java.util.LinkedHashSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

@ModEntry
public final class Client implements ClientModInitializer {

    public final static String MOD_ID = ClientRegistries.CLIENT_DEFAULT_NAMESPACE;
    private static final Logger log = LogManager.getLogger(Client.class);

    public final static class Functions implements Uninitialized {

        public final static Lock FUNCTION_INVOKE = Lock.build(Functions.class,"FunctionInvoke");

        public final static Identifier HIDE_WINDOW_HOST = id("hide_window_host");
        public final static Identifier SHOW_WINDOW_HOST = id("show_window_host");
        public final static Identifier FREE_WINDOW_HOST = id("free_window_host");
        public final static Identifier PUBLISHERS_POLL = id("publishers_poll");
        public final static Identifier IME_OPEN = id("ime_open");
        public final static Identifier IME_OFF = id("ime_off");
        public final static Identifier CLOSE_WINDOW_HOST = id("close_window_host");

        private Functions() {

        }

        @ApiSign.InternalApi(since = "0.0.3")
        public static void invoke(Identifier identifier) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            Function.clientHostInvoke(identifier);
        }

    }

    @ApiSign.InternalApi(since = "0.0.3")
    public static final class Publishers implements Uninitialized {

        public final static Identifier RELOAD_RESOURCES = id("reload_resources");
        public final static Identifier HOST_CREATION_COMPLETED = id("host_creation_completed");

        @Contract("null -> fail")
        public static @Nullable Publisher get(Identifier identifier) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            return ClientRegistries.PUBLISHER.get(identifier);
        }

        @Contract("null, _ -> fail")
        public static @NotNull Publisher createAndRegister(Identifier identifier, boolean disposable) {
            if (identifier == null) {
                throw new NullPointerException("identifier is null!");
            }
            if (ClientRegistries.PUBLISHER.contains(identifier)) {
                throw new IllegalArgumentException("The corresponding publisher already exists!");
            }
            Publisher publisher = new Publisher(identifier,disposable);
            ClientRegistries.PUBLISHER.register(publisher);
            return publisher;
        }

        @Contract("null -> fail")
        public static @NotNull Publisher createAndRegister(Identifier identifier) {
            return createAndRegister(identifier,false);
        }

        @Contract("null -> fail")
        public static @Nullable Identifier hostCreationCompletedSubscribe(Subscriber subscriber) {
            if (subscriber == null) {
                throw new NullPointerException("subscriber is null!");
            }
            Publisher publisher = get(HOST_CREATION_COMPLETED);
            if (publisher == null) {
                return null;
            }
            return publisher.subscribe(subscriber);
        }

    }

    public Client() {

    }



    @Override
    public void onInitialize() {
        log.info("Client initialization.");
        Identifier wcc = id("window_creation_config");
        // 预期模板
        Block expectedTemplate = createExpectedTemplate();
        ConfigGroup group = new ConfigGroup(wcc,expectedTemplate);
        ClientRegistries.CONFIG_GROUP.register(group);


        Publishers.createAndRegister(Publishers.HOST_CREATION_COMPLETED);
        Publishers.createAndRegister(Publishers.RELOAD_RESOURCES);

        Publishers.hostCreationCompletedSubscribe(_ -> {
            log.debug("这是一行host创建完成订阅的日志消息");
            log.debug("hello");
        });


        Function.register(Functions.HIDE_WINDOW_HOST,host -> {
            WindowHost window_host = WindowHost.check(host);
            GLFW.glfwHideWindow(window_host.window);
        });
        Function.register(Functions.FREE_WINDOW_HOST,host -> {
            WindowHost window_host = WindowHost.check(host);
            Function.invoke(Functions.HIDE_WINDOW_HOST,window_host);
            Event.free(window_host.window);
            window_host.free();
        });
        Function.register(Functions.SHOW_WINDOW_HOST,host -> {
            WindowHost window_host = WindowHost.check(host);
            GLFW.glfwShowWindow(window_host.window);
        });

        Function.register(Functions.IME_OPEN,host -> {
            WindowHost windowHost = WindowHost.check(host);
            CallbackContainer container = Event.get(windowHost.window);
            container.getIME().set(true);
        });
        Function.register(Functions.IME_OFF,host -> {
            WindowHost windowHost = WindowHost.check(host);
            CallbackContainer container = Event.get(windowHost.window);
            container.getIME().set(false);
        });
        Function.register(Functions.CLOSE_WINDOW_HOST,host -> {
            WindowHost windowHost = WindowHost.check(host);
            windowHost.close();
        });

        Function.register(Functions.PUBLISHERS_POLL,host -> {
            var publishers = ClientRegistries.PUBLISHER;
            var entries = new LinkedHashSet<>(publishers.entrySet());
            ClientEvent event = ClientEvent.create(Functions.FUNCTION_INVOKE,host);
            // 类型为Map.Entry<Identifier,Publisher>
            for (var entry : entries) {
                if (entry == null) continue;
                Identifier identifier = entry.getKey();
                Publisher publisher = entry.getValue();
                if (identifier == null) continue;
                if (publisher == null) continue;
                if (!publisher.isPublish()) continue;
                if (publisher.isPublishing()) continue;
                if (publisher.isDisposableConsumption() && publisher.isConsumed()) {
                    continue;
                }
                try {
                    publisher.poll(event.copy());
                } catch (Throwable e) {
                    log.error("An error occurred in the render loop when calling the [poll()] method of publisher: {}.",publisher);
                }
            }
        });
    }

    public static @Nullable ConfigGroup getWindowCreationConfigGroup() {
        Identifier wcc = id("window_creation_config");
        return ClientRegistries.CONFIG_GROUP.get(wcc);
    }

    public static @NonNull Block createExpectedTemplate() {
        Block expectedTemplate = Block.buildExpectedTemplateBlock();
        Block window = new Block("window");
        window.put("title", "Java Block Game Engine");
        window.put("samples", 0);
        Block position = new Block("position");
        position.put("center", true);
        position.put("x", Integer.MIN_VALUE);
        position.put("y", Integer.MIN_VALUE);
        position.lockout();
        window.put(position);
        Block size = new Block("size");
        size.put("maximized", false);
        size.put("width", 1280);
        size.put("height", 720);
        size.lockout();
        window.put(size);
        window.lockout();
        expectedTemplate.put(window);
        expectedTemplate.lockout();
        return expectedTemplate;
    }

    @Contract("null -> fail")
    static @NonNull Identifier id(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        return withClientNamespace(path);
    }

    @Contract("null -> fail")
    @ApiSign.InternalApi(since = "0.0.3")
    public static @NonNull Identifier withClientNamespace(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        return Identifier.withNamespace(ClientRegistries.CLIENT_DEFAULT_NAMESPACE,path);
    }

}
