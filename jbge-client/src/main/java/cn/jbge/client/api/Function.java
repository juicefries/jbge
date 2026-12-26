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
import cn.jbge.client.Client;
import io.github.juicefries.fct.sign.ApiSign;

/**
 * <h2>Client Function</h2>
 *
 * <p>
 *     Provides a functional interface for global calls.
 *     <br>
 *     A global function that can be called by any caller after registration.
 *     <br>
 *     It is not recommended to call casually.
 * </p>
 *
 * @author juicefries
 * @since 0.0.3
 * @version 1.0
 * @see Identifier
 * @see Host
 */
@FunctionalInterface
public interface Function {

    /**
     * The entry point that is called.
     * @param host The host passed in when triggered.
     * @since 0.0.3
     * @see Host
     */
    void onInvoke(Host host);

    /**
     * Register a function.
     * @param identifier Path identifier used for registration.
     * @param function Function to be registered.
     * @see ClientRegistries
     * @see Identifier
     * @see Function
     * @throws NullPointerException The passed-in parameter cannot be null.
     * @since 0.0.3
     */
    static void register(Identifier identifier,Function function) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (function == null) {
            throw new NullPointerException("function is null!");
        }
        ClientRegistries.FUNCTION.register(identifier, function);
    }

    /**
     * Call a function.
     *
     * <p>
     *     Directly find the corresponding function based on the parameters through the method and call it after passing in the host.
     *     <br>
     *     When calling the function, please wrap it with {@code try{} }.
     *     <br>
     *     The function does not guarantee that it will not produce errors.
     * </p>
     *
     * @param identifier The identifier corresponding to the function in the registry.
     * @param host The host provided to the function.
     * @throws NullPointerException The passed-in parameter cannot be null.
     * @throws NullPointerException The corresponding function cannot be null.
     * @throws IllegalArgumentException An error will be thrown when the passed identifier cannot find a function.
     * @since 0.0.3
     * @see Identifier
     * @see Host
     * @see ClientRegistries
     */
    static void invoke(Identifier identifier,Host host) throws NullPointerException,IllegalArgumentException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }

        if (host == null) {
            throw new NullPointerException("host is null!");
        }

        if (!ClientRegistries.FUNCTION.contains(identifier)) {
            throw new IllegalArgumentException("Function not found!");
        }

        Function function = ClientRegistries.FUNCTION.get(identifier);

        if (function == null) {
            throw new NullPointerException("Invalid function! The function is null!");
        }

        function.onInvoke(host);
    }

    /**
     * Call with a fixed host parameter.
     * @param identifier The corresponding function.
     * @since 0.0.3
     * @see Function#invoke(Identifier, Host)
     * @see Identifier
     */
    @ApiSign.NotRecommended(since = "0.0.3")
    static void clientHostInvoke(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        Identifier window_host = Client.withClientNamespace("window_host");

        RegistryKey<Host> hosts = ClientRegistries.HOST;
        if (!hosts.contains(window_host)) {
            throw new IllegalArgumentException("Specified host-[window_host] not found!");
        }
        Host host = ClientRegistries.HOST.get(window_host);
        if (host == null) {
            throw new NullPointerException("window host is null!");
        }
        invoke(identifier,host);
    }

}
