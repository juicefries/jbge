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

import org.jetbrains.annotations.ApiStatus;

/**
 * <h2>Client entry.</h2>
 *
 * <p>
 *     The entry interface for the client.
 *     <br>
 *     But I’m not sure what it’s used for; I just wrote it because it seemed fun.
 *     <br>
 *     That’s about it.
 * </p>
 *
 * @since 0.0.1
 * @see ClientRuntimeContext
 * @see ClientEvent
 */
public interface ClientEntrance {

    /**
     * Client initialization
     *
     * <p>
     *     The initialization call for the client.
     *     <br>
     *     Called when the client is initialized.
     *     <br>
     *     But I don’t know what it’s for.
     * </p>
     *
     * @param context Runtime context.
     * @since 0.0.1
     * @see ClientRuntimeContext
     */
    void onInitialize(ClientRuntimeContext context);

    /**
     * Terminate the call.
     *
     * <p>
     *     Called when the client ends operation.
     * </p>
     * @since 0.0.1
     */
    void onStop();

    /**
     * Events that may be received by the client.
     * <p>
     *     Used for direct communication with the client, but I don't know what it's for.
     * </p>
     * @param e Event received by the client.
     * @since 0.0.1
     * @see ClientEvent
     */
    @ApiStatus.Experimental
    default void event(ClientEvent e) {

    }

}
