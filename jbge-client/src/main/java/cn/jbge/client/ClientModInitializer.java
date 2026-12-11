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

import cn.jbge.api.ClientRegistries;
import cn.jbge.api.Identifier;
import cn.jbge.api.ModInitializer;
import cn.jbge.scene.PanelType;
import io.github.juicefries.fct.sign.ApiSign;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

public final class ClientModInitializer implements ModInitializer {

    public final static String MOD_ID = "jbge-client";

    public ClientModInitializer() {

    }

    @Override
    public void onInitialize() {
        Identifier id = id("panel");
        PanelType panelType = new PanelType(id);

        ClientRegistries.COMPONENT_TYPE.register(id,panelType);


        Identifier id1 = id("exit_game");
        ClientRegistries.CLIENT_GAME_EVENT.register(id1,context -> {

        });
    }

    @Contract("null -> fail")
    @ApiSign.InternalApi(since = "0.0.1")
    private static @NonNull Identifier id(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        return Identifier.withNamespace(MOD_ID,path);
    }

}
