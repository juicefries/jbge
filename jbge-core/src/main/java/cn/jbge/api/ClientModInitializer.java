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

/**
 * <h2>Client Mod Initializer</h2>
 *
 * <p>
 *     For specific usage, please refer to {@link ModInitializer},
 *     <br>
 *     this interface is used to describe the module entry point during the client initialization phase.
 *     <br>
 *     The core does not include the client's logic; it only contains the interface for description purposes.
 * </p>
 *
 * @see ModInitializer
 * @since 0.0.2
 * @author juicefries
 * @version 1.1
 */
@FunctionalInterface
public interface ClientModInitializer extends Initializer {

    /**
     * Client entry call
     *
     * <p>
     *     It will be called during the client initialization phase.
     * </p>
     *
     * @since 0.0.2
     */
    @Override
    void onInitialize();

}
