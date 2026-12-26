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

import io.github.juicefries.fct.util.Listener;

/**
 * <h2>Client Event Subscriber</h2>
 *
 * <p>
 *     Client subscription event interface.
 *     <br>
 *     Provide a unified interface solution.
 *     <br>
 *     Subscribe to the corresponding event notifications through the corresponding {@link Publisher}.
 * </p>
 *
 * @since 0.0.3
 * @version 1.0
 * @see ClientEvent
 * @see Publisher
 * @author juicefries
 */
@FunctionalInterface
public interface Subscriber extends Listener {

    /**
     * Called when the corresponding notification is triggered.
     *
     * <p>
     *     This method is called in the {@link Publisher#poll(ClientEvent)} of the method when {@link Publisher} is released.
     * </p>
     *
     * @param e Received client event data.
     * @since 0.0.3
     * @see ClientEvent
     */
    void onNotice(ClientEvent e);

    /**
     * Get the subscriber's name
     *
     * <p>
     *     It is not recommended to override unless necessary; this method is only used for debugging.
     * </p>
     *
     * @return Return the subscriber's name.
     * @since 0.0.3
     */
    @Override
    default String name() {
        return "Unnamed Subscriber";
    }

}
