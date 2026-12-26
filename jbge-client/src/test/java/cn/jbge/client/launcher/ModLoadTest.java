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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModLoadTest {

    @Test
    void loadsBuiltInModsAndWritesIndex() throws Exception {
        Path home = Files.createTempDirectory("jbge-mod-load-test");
        DesktopAssetsManager assets = new DesktopAssetsManager(home);

        DesktopClientBootstrap.bootstrap(assets, home);

        Path indexFile = home.resolve("mods/index.json");
        assertTrue(Files.exists(indexFile), "mods/index.json should be written");

        JsonObject index = JsonParser.parseString(Files.readString(indexFile, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(1, index.get("schemaVersion").getAsInt());

        JsonObject loader = index.getAsJsonObject("loader");
        assertEquals("builtin", loader.get("source").getAsString());
        assertEquals("cn.jbge.client.launcher.DesktopModLoader", loader.get("entrance").getAsString());

        JsonArray mods = index.getAsJsonArray("mods");
        assertEquals(2, mods.size(), "the engine and the client mod should be loaded from the class path");

        JsonObject core = mods.get(0).getAsJsonObject();
        assertEquals("java-block-game-engine", core.get("id").getAsString(), "the core mod must be loaded first");
        JsonArray coreMain = core.getAsJsonObject("entrypoints").getAsJsonArray("main");
        assertEquals("cn.jbge.JavaBlockGameEngine", coreMain.get(0).getAsString());
        assertTrue(core.get("initialized").getAsBoolean(), "the core mod should be initialized");

        JsonObject client = mods.get(1).getAsJsonObject();
        assertEquals("jbge-client", client.get("id").getAsString());
        JsonArray clientEntrypoints = client.getAsJsonObject("entrypoints").getAsJsonArray("client");
        assertEquals("cn.jbge.client.Client", clientEntrypoints.get(0).getAsString());
        assertTrue(client.get("initialized").getAsBoolean(), "the client mod should be initialized");
    }
}
