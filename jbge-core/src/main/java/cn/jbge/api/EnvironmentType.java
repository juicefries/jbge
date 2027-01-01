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
import org.jspecify.annotations.NonNull;

public enum EnvironmentType {
    All("all","All","ALL","*"),
    Client("client","Client","CLIENT"),
    Server("server","Server","SERVER");

    final String[] names;

    @Contract("null -> fail")
    EnvironmentType(String... names) {
        if (names == null) {
            throw new NullPointerException("names is null!");
        }
        for (String name : names) {
            if (name == null) {
                throw new NullPointerException("name is null!");
            }
            if (name.isBlank()) {
                throw new IllegalArgumentException("The name cannot be empty or consist only of whitespace.");
            }
        }
        this.names = names;
    }

    public String @NonNull [] getNames() {
        String[] names = new String[this.names.length];
        System.arraycopy(this.names, 0, names, 0, this.names.length);
        return names;
    }

    @Contract(value = "null -> false", pure = true)
    public boolean match(String string) {
        if (string == null) return false;
        for (String name : names) if (string.equals(name)) return true;
        return false;
    }

    @Contract("null -> fail")
    public @NonNull static EnvironmentType of(String type) {
        if (type == null) throw new NullPointerException("type is null!");
        if (All.match(type)) return All;
        if (Client.match(type)) return Client;
        if (Server.match(type)) return Server;
        throw new IllegalArgumentException("No matching type found!");
    }

    @Contract(value = "!null -> param1", pure = true)
    public @NonNull static EnvironmentType of(EnvironmentType type) {
        if (type == null) {
            return All;
        }
        return type;
    }

}
