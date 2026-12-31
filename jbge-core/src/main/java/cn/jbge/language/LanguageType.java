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

package cn.jbge.language;

import cn.jbge.api.Identifier;
import cn.jbge.api.Registrable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * <h2>A language type, declared by its name.</h2>
 *
 * <p>
 *     The name must be non-null and not blank. The identifier is derived from
 *     the name under the default namespace, so different names produce
 *     different identifiers instead of conflicting in the registry.
 *     Instances are immutable; Java serialization validates the name again
 *     when an instance is deserialized.
 * </p>
 *
 * @author juicefries
 * @version 1.0
 * @since 0.0.4
 * @see Registrable
 * @see Identifier
 * @see Serializable
 */
public final class LanguageType implements Registrable<LanguageType>, Serializable {

    @Serial
    private final static long serialVersionUID = -1613589672;

    /**
     * The name of this language type.
     *
     * @since 0.0.4
     */
    public final String name;

    /**
     * Creates a language type and validates its name.
     *
     * @param name the name of the language type
     * @throws NullPointerException if {@code name} is null
     * @throws IllegalArgumentException if {@code name} is blank
     * @since 0.0.4
     */
    public LanguageType(String name) throws NullPointerException, IllegalArgumentException {
        validate(name);
        this.name = name;
    }

    /**
     * Returns the identifier derived from this language type's name.
     *
     * @return the language type identifier in the default namespace
     * @since 0.0.4
     * @see Identifier
     */
    @Override
    public @NonNull Identifier getIdentifier() {
        return Identifier.withDefaultNamespace(name);
    }

    /**
     * Returns the name of this language type.
     *
     * @return the language type name
     * @since 0.0.4
     */
    public String getName() {
        return name;
    }

    /**
     * Returns this language type.
     *
     * @return this language type
     * @since 0.0.4
     */
    @Override
    public LanguageType quote() {
        return this;
    }

    /**
     * Returns the name of this language type.
     *
     * @return the language type name
     * @since 0.0.4
     */
    @Override
    public @NotNull String toString() {
        return name;
    }

    /**
     * Compares this language type with another object for equality.
     *
     * <p>
     *     Two language types are equal when their names are equal.
     * </p>
     *
     * @param object the object to compare with
     * @return {@code true} if {@code object} is an equal language type, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof LanguageType other)) {
            return false;
        }
        return Objects.equals(name, other.name);
    }

    /**
     * Returns a hash code for this language type.
     *
     * @return the hash code
     * @since 0.0.4
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    /**
     * Validates the name of a language type.
     *
     * @param name the name of the language type
     * @throws NullPointerException if {@code name} is null
     * @throws IllegalArgumentException if {@code name} is blank
     */
    private static void validate(String name) {
        if (name == null) {
            throw new NullPointerException("name is null!");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("The name of the language type cannot be an empty string or consist only of whitespace.");
        }
    }

    /**
     * Serialization hook that writes the name field.
     *
     * @param out the object output stream
     * @throws IOException if writing fails
     * @throws NullPointerException if {@code out} is null
     * @since 0.0.4
     */
    @Serial
    @Contract("null -> fail")
    private void writeObject(ObjectOutputStream out) throws IOException {
        if (out == null) {
            throw new NullPointerException("(ObjectOutputStream) value is null!");
        }
        out.defaultWriteObject();
    }

    /**
     * Deserialization hook that reads the name field and validates it again.
     *
     * <p>
     *     An invalid deserialized name is rejected by the same checks used by
     *     the constructor.
     * </p>
     *
     * @param in the object input stream
     * @throws IOException if reading fails
     * @throws ClassNotFoundException if a serialized class cannot be found
     * @throws NullPointerException if the deserialized name is null
     * @throws IllegalArgumentException if the deserialized name is blank
     * @since 0.0.4
     */
    @Serial
    @Contract("null -> fail")
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        if (in == null) {
            throw new NullPointerException("(ObjectInputStream) value is null!");
        }
        in.defaultReadObject();
        validate(name);
    }

}
