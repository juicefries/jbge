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


import cn.jbge.api.Renderer;
import io.github.juicefries.fct.lwjgl.LwjglConfig;
import io.github.juicefries.fct.lwjgl.LwjglContainer;
import io.github.juicefries.fct.lwjgl.WindowHint;
import io.github.juicefries.fct.lwjgl.callback.Event;
import io.github.juicefries.fct.lwjgl.callback.listener.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <h2>Default desktop client entry</h2>
 *
 * <p>
 *     The desktop client of {@code JBGE} uses this entry point by default.
 *     <br>
 *     If you want to write your own, you don't have to use this one.
 *     <br>
 *     I don't really know why it needs to be divided, but I felt it might be useful later, so I wrote it.
 * </p>
 *
 * @since 0.0.1
 * @author juicefries
 */
public final class DesktopClientEntrance implements ClientEntrance {


    private static final Logger log = LogManager.getLogger(DesktopClientEntrance.class);

    Renderer renderer;

    public DesktopClientEntrance() {

    }

    @Override
    public void onInitialize(ClientRuntimeContext context) {

    }

    @Override
    public void onStop() {

    }

    @SuppressWarnings("UnnecessaryModifier")
    public static void main(String[] args) {
        RuntimeContext.initialize(DesktopClientEntrance.class,args);
        log.info("Runtime context initialization completed, starting execution.");

        Path home = Path.of(RuntimeContext.getHomePath());
        DesktopAssetsManager assets = new DesktopAssetsManager(home);
        DesktopClientBootstrap.bootstrap(assets, home);

        if (!GLFW.glfwInit()) {
            log.warn("GLFW initialization failed and has exited prematurely.");
            return;
        }
        LwjglConfig lwjglConfig = new LwjglConfig(true);
        lwjglConfig.setTitle("Java Block Game Engine");
        lwjglConfig.setCenter(true);
        lwjglConfig.setSize(1280,720);
        lwjglConfig.setHint(WindowHint.SAMPLES.set(8));
        lwjglConfig.setHint(WindowHint.CONTEXT_VERSION_MAJOR.set(3));
        lwjglConfig.setHint(WindowHint.CONTEXT_VERSION_MINOR.set(3));
        lwjglConfig.setHint(WindowHint.OPENGL_PROFILE.set(GLFW.GLFW_OPENGL_CORE_PROFILE));
        lwjglConfig.setHint(WindowHint.OPENGL_FORWARD_COMPAT.set(true));
        long window = LwjglContainer.create(lwjglConfig);
        GLFW.glfwMakeContextCurrent(window);
        GL.createCapabilities();
        Event.bind(window);
        Event.get(window).getIME().set(false);
        AtomicBoolean end = new AtomicBoolean(false);
        CloseAdapter.mount(_ -> end.set(true));

        GLFW.glfwShowWindow(window);
        while (!end.get()) {
            Event.run(window);

            GLFW.glfwSwapBuffers(window);
        }
        GLFW.glfwHideWindow(window);
        Event.free(window);
        LwjglContainer.free(window);
        GLFW.glfwTerminate();
        log.info("Run finished, program exited.");
    }

}
