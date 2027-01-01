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

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface Invoke {

    void onInvoke() throws Throwable;

    @Contract("null, _ -> fail; !null, null -> fail")
    static void register(Identifier identifier,Invoke invoke) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (invoke == null) {
            throw new NullPointerException("invoke is null!");
        }
        Registries.INVOKE.register(identifier,invoke);
    }

    @Contract("null -> fail")
    static @Nullable Invoke get(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        return Registries.INVOKE.get(identifier);
    }

    static void invoke(Identifier identifier) throws Throwable {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        Invoke invoke = get(identifier);
        if (invoke == null) {
            throw new NullPointerException("invoke is null!");
        }
        invoke.onInvoke();
    }

}
