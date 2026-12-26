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

package cn.jbge.client.event;

import cn.jbge.api.Identifier;
import cn.jbge.client.Client;
import cn.jbge.client.api.ClientRegistries;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Uninitialized;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@ApiSign.InternalApi(since = "0.0.3")
public final class Publishers implements Uninitialized {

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
    public static @NonNull Identifier hostCreationCompletedSubscribe(Subscriber subscriber) {
        if (subscriber == null) {
            throw new NullPointerException("subscriber is null!");
        }
        return Client.HOST_CREATION_COMPLETED.subscribe(subscriber);
    }

}
