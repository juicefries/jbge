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
 * <h2>AbstractRegistrable</h2>
 *
 * <p>
 *     A minimal abstract implementation of {@link Registrable2} that adds no
 *     identifier storage or other behavior.
 *     <br>
 *     Subclasses are responsible for implementing {@link #getIdentifier()}. The
 *     no-argument constructor is protected so this class can only be subclassed.
 *     <br>
 *     This class implements {@code Registrable2<AbstractRegistrable>}, so the
 *     inherited {@code quote()} and {@code oneself()} methods return
 *     {@code AbstractRegistrable}, not a concrete subclass type. A class that
 *     needs its own type there should implement {@code Registrable2<ItsOwnType>}
 *     directly.
 *     <br>
 *     This is one of three optional abstract base classes. Implementing
 *     {@link Registrable2} directly is generally clearer; these classes are only
 *     provided as conveniences.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @see Registrable
 * @see Registrable2
 * @see AbstractRegistrable2
 * @see AbstractRegistrable3
 */
public abstract class AbstractRegistrable implements Registrable2<AbstractRegistrable> {

    /**
     * <h2>AbstractRegistrable</h2>
     *
     * <p>
     *     Creates a registrable instance for a subclass. No identifier is stored
     *     by this class.
     * </p>
     *
     * @since 0.0.5
     */
    protected AbstractRegistrable() {

    }

}
