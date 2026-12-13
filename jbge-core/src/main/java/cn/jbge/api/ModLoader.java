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

import cn.jbge.asset.AssetsManager;

import java.nio.file.Path;
import java.util.List;

/**
 * <h2>Mod loader</h2>
 *
 * <p>
 *     The public entry point of a mod loader.
 *     <br>
 *     A mod loader is specified by {@code data/<mod id>/mod_loader.json}
 *     and is replaced as a whole, so at most one loader is active at a time.
 *     <br>
 *     The loader scans the built-in mods and the mods directory,
 *     resolves the dependency order and initializes every mod entry point.
 *     <br>
 *     Entry points are initialized in phases: every {@code main} entry point
 *     is called first, then every {@code client} entry point. A host that is
 *     not a client only calls the {@code main} entry points.
 *     <br>
 *     A mod without a declared entry point is still discovered and ordered,
 *     but it is never initialized.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public interface ModLoader {

    /**
     * Load every mod of the game.
     *
     * @param assets the assets manager, used for reading every resource.
     * @param home   the runtime directory of the game.
     * @return every discovered mod, in load order.
     * @throws RuntimeException when the mods cannot be loaded.
     * @since 0.0.1
     */
    List<ModInfo> load(AssetsManager assets, Path home);
}
