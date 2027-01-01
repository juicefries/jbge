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
 * <h2>Registrable2</h2>
 *
 * <p>
 *     A self-typed extension of {@link Registrable} for registrable classes that
 *     are their own registry values.
 *     <br>
 *     The recursive type parameter allows {@link #quote()} and {@link #oneself()}
 *     to return the concrete implementing type, so implementations do not need to
 *     override both methods individually.
 *     <br>
 *     The default {@code quote()} casts {@code this} to {@code T} without a
 *     runtime check. An implementation must therefore declare its own type as the
 *     type argument, for example {@code MyType implements Registrable2<MyType>}.
 *     <br>
 *     This is an optional convenience interface. A class may instead implement
 *     {@link Registrable} directly or extend one of the abstract helper classes
 *     such as {@link AbstractRegistrable}.
 * </p>
 *
 * @param <T> the concrete self type, which must implement {@code Registrable2<T>}
 * @author juicefries
 * @since 0.0.5
 * @version 1.0
 * @see Registrable
 * @see AbstractRegistrable
 * @see AbstractRegistrable2
 * @see AbstractRegistrable3
 */
public interface Registrable2<T extends Registrable2<T>> extends Registrable<T> {

    /**
     * <h2>oneself</h2>
     *
     * <p>
     *     Returns the result of {@link #quote()}; by default this is the object
     *     itself as the concrete self type.
     * </p>
     *
     * @return this object as {@code T}
     * @since 0.0.5
     */
    @Override
    default T oneself() {
        return quote();
    }

    /**
     * <h2>quote</h2>
     *
     * <p>
     *     Returns this object cast to {@code T}. The cast is unchecked and relies
     *     on the implementation declaring itself as the type argument.
     * </p>
     *
     * @return this object as {@code T}
     * @since 0.0.5
     */
    @Override
    default T quote() {
        //noinspection unchecked
        return (T) this;
    }

}
