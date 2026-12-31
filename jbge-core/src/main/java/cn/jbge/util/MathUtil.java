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

package cn.jbge.util;

import io.github.juicefries.fct.sign.Uninitialized;

public final class MathUtil implements Uninitialized {


    /**
     * Determine whether val is an integer multiple of unit, including zero and negative multiples.
     * @param unit The size of each unit, must be positive.
     * @param val  The value to check.
     * @return true indicates that val can be evenly divided by unit, false otherwise.
     * @throws IllegalArgumentException if unit <= 0.
     * @since 0.0.3
     */
    public static boolean match(long unit, long val) {
        if (unit <= 0) {
            throw new IllegalArgumentException("unit must be positive!");
        }
        return val % unit == 0;
    }

    private MathUtil(){

    }

}
