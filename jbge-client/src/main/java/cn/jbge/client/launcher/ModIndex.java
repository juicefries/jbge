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

import cn.jbge.api.ModInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * <h2>Mod index</h2>
 *
 * <p>
 *     The content of {@code mods/index.json}, describing the active mod loader
 *     and every loaded mod in load order.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public final class ModIndex {

    private int schemaVersion = 1;
    private LoaderInfo loader;
    private List<ModInfo> mods = new ArrayList<>();

    public ModIndex() {

    }

    public int getSchemaVersion() {
        return schemaVersion;
    }

    public void setSchemaVersion(int schemaVersion) {
        this.schemaVersion = schemaVersion;
    }

    public LoaderInfo getLoader() {
        return loader;
    }

    public void setLoader(LoaderInfo loader) {
        this.loader = loader;
    }

    public List<ModInfo> getMods() {
        return mods;
    }

    public void setMods(List<ModInfo> mods) {
        this.mods = mods == null ? new ArrayList<>() : mods;
    }
}
