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

import java.io.Serial;
import java.io.Serializable;

/**
 * <h2>PropertiesType</h2>
 *
 * <p>
 *     The value types supported by {@link Properties}.
 *     <br>
 *     Each constant maps to one Java wrapper type:
 *     {@link #Int} to {@link Integer}, {@link #Float} to {@link Float},
 *     {@link #Bool} to {@link Boolean}, and {@link #String} to {@link String}.
 * </p>
 *
 * @since 0.0.4
 * @version 1.0
 * @author juicefries
 * @see Properties
 */
public enum PropertiesType implements Serializable {

    /**
     * An {@link Integer} value.
     * @since 0.0.4
     */
    Int(Integer.class),

    /**
     * A {@link Float} value.
     * @since 0.0.4
     */
    Float(Float.class),

    /**
     * A {@link Boolean} value.
     * @since 0.0.4
     */
    Bool(Boolean.class),

    /**
     * A {@link String} value.
     * @since 0.0.4
     */
    String(String.class);

    @Serial
    private final static long serialVersionUID = 0L;

    public final Class<?> type;

    // 没什么用的标记，就是记录一下指向的类型，实际用不到。
    PropertiesType(Class<?> type) {
        if (type == null) {
            throw new NullPointerException("type is null!");
        }
        this.type = type;
    }

    public Class<?> getType() {
        return type;
    }

}
