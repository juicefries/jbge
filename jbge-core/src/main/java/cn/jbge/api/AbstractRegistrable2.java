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
 * <h2>AbstractRegistrable2</h2>
 *
 * <p>
 *     An abstract {@link Registrable2} implementation that stores its identifier
 *     in a {@code protected} field visible only to subclasses.
 *     <br>
 *     The stored identifier is not final: subclasses can reassign
 *     {@link #identifier}, and {@link #getIdentifier()} always returns its
 *     current value. The constructor rejects {@code null}.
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
 * @see AbstractRegistrable3
 */
public abstract class AbstractRegistrable2 extends AbstractRegistrable {

    /**
     * <h2>identifier</h2>
     *
     * <p>
     *     The identifier returned by {@link #getIdentifier()}. It is visible only
     *     to subclasses and is not final, so subclasses may replace it.
     * </p>
     *
     * @since 0.0.5
     */
    protected Identifier identifier;

    /**
     * <h2>AbstractRegistrable2</h2>
     *
     * <p>
     *     Creates a registrable with the given initial identifier.
     * </p>
     *
     * @param identifier the initial identifier, cannot be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.5
     */
    protected AbstractRegistrable2(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
    }

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the current value of {@link #identifier}.
     * </p>
     *
     * @return the identifier currently stored in the protected field
     * @since 0.0.5
     */
    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

}
