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
 * <h2>With an identifier.</h2>
 *
 * <p>
 *     An interface with a method that returns an identifier.
 *     <br>
 *     When implementing, the returned identifier should be a fixed field, and it is recommended to add the modifier {@code final}.
 *     <br>
 *     This interface is generally not needed.
 * </p>
 *
 * @since 0.0.4
 * @author juicefries
 * @see Identifier
 */
@FunctionalInterface
public interface WithIdentifier {

    /**
     * Get identifier.
     * @return Return an identifier, which should be a fixed field and remain unchanged.
     * @since 0.0.4
     * @see Identifier
     */
    Identifier getIdentifier();

}
