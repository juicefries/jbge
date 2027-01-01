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

import org.jspecify.annotations.NonNull;

/**
 * <h2>AbstractRegistrable3</h2>
 *
 * <p>
 *     An abstract {@link Registrable2} implementation whose identifier is public
 *     and fixed.
 *     <br>
 *     The {@link #identifier} field is {@code public final}, initialized once by
 *     the constructor and returned by {@link #getIdentifier()}. Other code can
 *     read it directly, and the reference cannot be reassigned. The constructor
 *     rejects {@code null}.
 *     <br>
 *     Because this class extends {@link AbstractRegistrable}, it implements
 *     {@code Registrable2<AbstractRegistrable>}; the inherited {@code quote()} and
 *     {@code oneself()} methods return {@code AbstractRegistrable}, not a concrete
 *     subclass type. A class that needs its own type there should implement
 *     {@code Registrable2<ItsOwnType>} directly.
 *     <br>
 *     This class is an optional convenience; implementing {@link Registrable2}
 *     directly is generally clearer.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @see Registrable
 * @see Registrable2
 * @see AbstractRegistrable
 * @see AbstractRegistrable2
 * @see Identifier
 */
public abstract class AbstractRegistrable3 extends AbstractRegistrable {

    /**
     * <h2>identifier</h2>
     *
     * <p>
     *     The public, fixed identifier of this registrable object. It is set once
     *     by the constructor and cannot be {@code null}.
     * </p>
     *
     * @since 0.0.5
     * @see Identifier
     */
    public final Identifier identifier;

    /**
     * <h2>AbstractRegistrable3</h2>
     *
     * <p>
     *     Creates a registrable with the given fixed identifier.
     * </p>
     *
     * @param identifier the identifier, cannot be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.5
     * @see Identifier
     */
    protected AbstractRegistrable3(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
    }

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the public, fixed {@link #identifier}.
     * </p>
     *
     * @return the identifier passed to the constructor
     * @since 0.0.5
     * @see Identifier
     */
    @Override
    public @NonNull Identifier getIdentifier() {
        return identifier;
    }

}
