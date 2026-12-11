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
        assertEquals("cn.jbge.client.DesktopModLoader", loader.get("entrance").getAsString());

        JsonArray mods = index.getAsJsonArray("mods");
        assertEquals(4, mods.size(), "all four built-in mods should be loaded");

        String first = mods.get(0).getAsJsonObject().get("id").getAsString();
        assertEquals("java-block-game-engine", first, "the core mod must be loaded first");

        int sml = -1;
        int saa = -1;
        for (int i = 0; i < mods.size(); i++) {
            String id = mods.get(i).getAsJsonObject().get("id").getAsString();
            if (id.equals("jbge-standard-material-library")) {
                sml = i;
            }
            if (id.equals("jbge-survival-and-adventure")) {
                saa = i;
            }
        }
        assertTrue(sml >= 0, "the standard material library should be loaded");
        assertTrue(saa >= 0, "the survival and adventure mod should be loaded");
        assertTrue(sml < saa, "sml should be loaded before saa, because saa depends on it");
    }
}
