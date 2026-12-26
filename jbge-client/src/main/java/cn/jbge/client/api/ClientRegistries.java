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

import cn.jbge.api.Identifier;
import cn.jbge.api.RegistryKey;
import cn.jbge.client.event.Publisher;
import io.github.juicefries.fct.sign.Uninitialized;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

public final class ClientRegistries implements Uninitialized {

    public final static String CLIENT_DEFAULT_NAMESPACE = "jbge-client";
    public final static RegistryKey<RegistryKey<?>> ROOT;
    public final static RegistryKey<ConfigGroup> CONFIG_GROUP;
    public final static RegistryKey<Publisher> PUBLISHER;
    public final static RegistryKey<Function> FUNCTION;
    public final static RegistryKey<Host> HOST;

    static {
        Identifier identifier = Identifier.withNamespace(CLIENT_DEFAULT_NAMESPACE,"root");
        ROOT = RegistryKey.build(identifier,null);
        CONFIG_GROUP = child("config_group");
        PUBLISHER = child("publisher");
        FUNCTION = child("function");
        HOST = child("host");
    }


    @Contract("null -> fail")
    public static <T> @NonNull RegistryKey<T> child(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        var identifier = Identifier.withNamespace(CLIENT_DEFAULT_NAMESPACE,path);
        RegistryKey<T> key = RegistryKey.build(identifier, ROOT);
        ROOT.register(key.getIdentifier(), key);
        return key;
    }

    private ClientRegistries() {

    }

}
