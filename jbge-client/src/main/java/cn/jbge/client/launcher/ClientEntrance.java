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


import cn.jbge.client.Client;
import cn.jbge.client.Client.Functions;
import cn.jbge.client.api.ClientRegistries;
import cn.jbge.client.event.ClientEvent;
import cn.jbge.client.event.Publisher;
import io.github.juicefries.fct.lwjgl.GLDrawingState;
import io.github.juicefries.fct.lwjgl.callback.Event;
import io.github.juicefries.fct.lwjgl.callback.event.CloseEvent;
import io.github.juicefries.fct.lwjgl.callback.listener.CloseAdapter;
import io.github.juicefries.fct.lwjgl.callback.listener.KeyAdapter;
import io.github.juicefries.fct.util.Lock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;

public final class ClientEntrance {


    private static final Logger log = LogManager.getLogger(ClientEntrance.class);
    private final static Lock MAIN_THREAD_INVOKE = Lock.build(ClientEntrance.class,"MainThreadInvoke");
    private final static Lock RENDER_LOOP_INVOKE = Lock.build(ClientEntrance.class,"RenderLoopInvoke");

    static void main(String[] args) {
        RuntimeContext.initialize(ClientEntrance.class,args);
        log.info("Runtime context initialization completed, starting execution.");

        Path home = Path.of(RuntimeContext.getHomePath());
        DesktopAssetsManager assets = new DesktopAssetsManager(home);
        DesktopClientBootstrap.bootstrap(assets, home);

        if (!GLFW.glfwInit()) {
            log.warn("GLFW initialization failed and has exited prematurely.");
            return;
        }
        WindowHost host = WindowHost.build(Client.withClientNamespace("window_host"));
        long window = host.window;
        ClientRegistries.HOST.register(host);
        Publisher hostCreationCompleted = Client.Publishers.get(Client.Publishers.HOST_CREATION_COMPLETED);
        if (hostCreationCompleted != null) {
            hostCreationCompleted.publish();
            hostCreationCompleted.poll(ClientEvent.create(MAIN_THREAD_INVOKE,host));
        }
        Functions.invoke(Functions.IME_OFF);
        CloseAdapter.mount(_ -> {
            log.info("Trigger closed, request to set the close flag has been made. ");
            Functions.invoke(Functions.CLOSE_WINDOW_HOST);
        });
        KeyAdapter.press(e -> {
            if (e.key() == GLFW.GLFW_KEY_ESCAPE) {
                log.info("The player presses the [ESC] key to exit the test.");
                CloseEvent.send(window);
            }
        });
        GLDrawingState drawingState = new GLDrawingState();
        drawingState.bind(window);

        Functions.invoke(Functions.SHOW_WINDOW_HOST);
        try (SimpleVoxelScene scene = new SimpleVoxelScene(window, drawingState)) {
            while (!host.isClose()) {
                Event.run(window);
                Functions.invoke(Functions.PUBLISHERS_POLL);
                scene.frame();

                GLFW.glfwSwapBuffers(window);
            }
        } finally {
            Functions.invoke(Functions.FREE_WINDOW_HOST);
            GLFW.glfwTerminate();
            log.info("Run finished, program exited.");
        }
    }



}
