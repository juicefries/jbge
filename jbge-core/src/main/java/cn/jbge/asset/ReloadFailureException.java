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

package cn.jbge.asset;

import java.io.Serializable;

/**
 * <h2>Thrown when reloading an asset fails.</h2>
 *
 * <p>
 *     This unchecked exception is the failure signal of the {@link Reloadable}
 *     contract. An implementation throws it when its data cannot be read again
 *     from its source, for example because of an I/O error or invalid content.
 *     <br>
 *     A low-level cause can be supplied with the {@link #ReloadFailureException(String, Throwable)}
 *     or {@link #ReloadFailureException(Throwable)} constructor so that callers can
 *     inspect why the reload failed.
 *     <br>
 *     Because it extends {@link RuntimeException}, a failing reload can be reported
 *     without adding checked exceptions to the {@link Reloadable#reload()} signature.
 * </p>
 *
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @since 0.0.4
 * @version 1.0
 * @see Reloadable
 */
public class ReloadFailureException extends RuntimeException implements Serializable {

    /**
     * Serialization version UID.
     */
    @java.io.Serial
    private final static long serialVersionUID = 0x999FFFL;

    /**
     * Creates a reload failure exception with no detail message or cause.
     *
     * @since 0.0.4
     */
    public ReloadFailureException() {
        super();
    }

    /**
     * Creates a reload failure exception with the specified detail message.
     *
     * @param message the detail message, or {@code null}
     * @since 0.0.4
     */
    public ReloadFailureException(String message) {
        super(message);
    }

    /**
     * Creates a reload failure exception with the specified detail message and cause.
     *
     * @param message the detail message, or {@code null}
     * @param cause the cause of this failure, or {@code null}
     * @since 0.0.4
     */
    public ReloadFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a reload failure exception with the specified cause.
     *
     * <p>
     *     The detail message is derived from {@code cause.toString()}.
     * </p>
     *
     * @param cause the cause of this failure, or {@code null}
     * @since 0.0.4
     */
    public ReloadFailureException(Throwable cause) {
        super(cause);
    }

    /**
     * Creates a reload failure exception with the specified detail message, cause,
     * suppression control and writable stack trace setting.
     *
     * @param message the detail message, or {@code null}
     * @param cause the cause of this failure, or {@code null}
     * @param enableSuppression whether suppression is enabled
     * @param writableStackTrace whether the stack trace is writable
     * @since 0.0.4
     */
    protected ReloadFailureException(String message, Throwable cause,
                               boolean enableSuppression,
                               boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
