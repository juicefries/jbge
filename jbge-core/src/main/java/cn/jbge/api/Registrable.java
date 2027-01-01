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

import org.jetbrains.annotations.ApiStatus;

/**
 * <h2>Registrable</h2>
 *
 * <p>
 *     An interface for objects that can be registered in a {@link RegistryKey}.
 *     <br>
 *     A registrable supplies the registration key through
 *     {@link #getIdentifier()} and the value actually stored in the registry
 *     through {@link #quote()}; {@code quote()} usually returns {@code this}.
 *     <br>
 *     Implementations may implement this interface directly, implement the
 *     self-typed {@link Registrable2} convenience interface, or extend one of the
 *     optional abstract helper classes such as {@link AbstractRegistrable}.
 * </p>
 *
 * @param <T> the type stored in the registry
 * @since 0.0.3
 * @version 1.0
 * @see WithIdentifier
 * @see RegistryKey#register(Registrable)
 * @see Registrable2
 */
@ApiStatus.Experimental
public interface Registrable<T> extends WithIdentifier {

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the identifier used as the registration key.
     *     <br>
     *     Implementations should return a fixed field and keep the value unchanged
     *     for the lifetime of the object.
     * </p>
     *
     * @return the registration identifier
     * @since 0.0.3
     * @see WithIdentifier#getIdentifier()
     */
    @Override
    Identifier getIdentifier();

    /**
     * <h2>oneself</h2>
     *
     * <p>
     *     Returns the object itself. {@link Registrable2} overrides this method to
     *     return the concrete self type.
     * </p>
     *
     * @return this registrable object
     * @since 0.0.3
     */
    default Registrable<T> oneself() {
        return this;
    }

    /**
     * <h2>quote</h2>
     *
     * <p>
     *     Returns the value that should be stored in the registry under
     *     {@link #getIdentifier()}. This is usually the object itself, but an
     *     implementation may return another object.
     * </p>
     *
     * @return the value to register
     * @since 0.0.3
     * @see RegistryKey#register(Registrable)
     */
    T quote();

}
