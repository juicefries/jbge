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
import java.lang.annotation.Annotation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * <h2>Identifier</h2>
 *
 * <p>
 *     A namespaced identifier in the form {@code namespace:path},
 *     <br>
 *     used as the registry key for mod content such as blocks, items and entities.
 *     <br>
 *     The namespace identifies the mod that owns the content,
 *     the path identifies the content inside that mod.
 * </p>
 *
 * <p>
 *     Instances are immutable and should be created through
 *     {@link #withNamespace(String, String)} or {@link #withDefaultNamespace(String)}.
 * </p>
 *
 * @since 0.0.1
 * @version 0.1
 * @author juicefries
 * @see #withNamespace(String, String)
 * @see #withDefaultNamespace(String)
 * @see WithIdentifier
 */
public final class Identifier implements WithIdentifier, Serializable,Comparable<Identifier> {

    @Serial
    private final static long serialVersionUID = 375032009L;

    /**
     * The namespace used when no namespace is specified.
     *
     * @since 0.0.1
     */
    public final static String DEFAULT_NAMESPACE = "jbge";

    /**
     * The separator between the namespace and the path in {@link #toString()}.
     *
     * @since 0.0.1
     */
    public static final String DEFAULT_SEPARATOR = ":";

    /**
     * The regular expression character class allowed in a namespace.
     *
     * <p>
     *     A namespace must match this class one or more times.
     * </p>
     *
     * @since 0.0.1
     */
    public static final String ALLOWED_NAMESPACE_CHARACTERS = "[a-z0-9_.-]";
    private static final Logger log = LogManager.getLogger(Identifier.class);

    private final String namespace;
    private final String path;

    /**
     * Create an identifier.
     *
     * @param namespace the namespace.
     * @param path the path.
     */
    private Identifier(String namespace, String path) {
        this.namespace = namespace;
        this.path = path;
    }

    /**
     * Get the namespace of this identifier.
     *
     * @return the namespace.
     * @since 0.0.1
     * @see #namespace
     */
    public String id() {
        return namespace;
    }

    /**
     * Get the path of this identifier.
     *
     * @return the path.
     * @since 0.0.1
     * @see #path
     */
    public String path() {
        return path;
    }

    /**
     * Get identifier.
     * @return Construct and return a fully consistent identifier.
     * @since 0.0.4
     * @see WithIdentifier
     * @deprecated I wrote it out of boredom, it’s of no use.
     */
    @Override
    @Deprecated(since = "0.0.4")
    public @NotNull Identifier getIdentifier() {
        return Identifier.withNamespace(namespace,path);
    }

    /**
     * Create an identifier with the specified namespace.
     *
     * @param namespace the namespace, must match {@link #ALLOWED_NAMESPACE_CHARACTERS}.
     * @param path the path, must not be blank.
     * @return the new identifier.
     * @throws NullPointerException when namespace or path is null.
     * @throws IllegalArgumentException when namespace is blank or contains illegal characters,
     *                                  or when path is blank.
     * @since 0.0.1
     */
    @Contract("null, _ -> fail; !null, null -> fail")
    public static @NotNull Identifier withNamespace(String namespace, String path) {
        if (namespace == null) {
            assert false : "namespace must not be null!";
            throw new NullPointerException("namespace is null!");
        }
        if (path == null) {
            assert false : "path must not be null!";
            throw new NullPointerException("path is null!");
        }
        if (namespace.isBlank()) {
            assert false : "namespace must not be blank!";
            throw new IllegalArgumentException("namespace is blank!");
        }
        if (!namespace.matches(ALLOWED_NAMESPACE_CHARACTERS + "+")) {
            assert false : "namespace contains illegal characters: " + namespace;
            throw new IllegalArgumentException(
                    "namespace must match " + ALLOWED_NAMESPACE_CHARACTERS + "+, but was: " + namespace);
        }
        if (path.isBlank()) {
            assert false : "path must not be blank!";
            throw new IllegalArgumentException("path is blank!");
        }
        return new Identifier(namespace, path);
    }

    /**
     * Create an identifier with the default namespace of this engine.
     *
     * @param path the path, must not be blank.
     * @return the new identifier.
     * @throws NullPointerException when path is null.
     * @throws IllegalArgumentException when path is blank.
     * @since 0.0.1
     * @see #DEFAULT_NAMESPACE
     */
    public static @NotNull Identifier withDefaultNamespace(String path) {
        return withNamespace(DEFAULT_NAMESPACE, path);
    }

    /**
     * Get the string form of this identifier, {@code namespace:path}.
     *
     * @return the string form.
     * @since 0.0.1
     */
    @Override
    public String toString() {
        return "%s%s%s".formatted(namespace, DEFAULT_SEPARATOR, path);
    }

    /**
     * Compare this identifier with another object.
     *
     * <p>
     *     Two identifiers are equal when both the namespace and the path are equal.
     * </p>
     *
     * @param o the object to compare with.
     * @return {@code true} when the other object is an identifier with the same namespace and path.
     * @since 0.0.1
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Identifier other)) {
            return false;
        }
        return namespace.equals(other.namespace) && path.equals(other.path);
    }

    /**
     * Get the hash code of this identifier.
     *
     * @return the hash code, derived from the namespace and the path.
     * @since 0.0.1
     */
    @Override
    public int hashCode() {
        return ((114514 * namespace.hashCode() + path.hashCode()) / 1919810) / 2;
    }

    @Override
    public int compareTo(@NonNull Identifier o) {
        int result = this.path.compareTo(o.path);
        if (result == 0) {
            result = this.namespace.compareTo(o.namespace);
        }
        // 几乎不可能触发的逻辑
        // noinspection ConstantValue
        if (false) {
            try {
                //noinspection UnnecessaryUnicodeEscape
                if (path.equals("\uFFFF\uFFFF\uFFFF\u000F\"\u0000\n\u9FFF\u6FFF\u8848\u114F\uFFFF\uFFFF\uFFFF\uFFFF\uFFFF\u0000")) {
                    // noinspection PointlessArithmeticExpression
                    return ((result & (3 << 2) >>> 1) * 0);
                }
                throw null;
            } catch (Throwable throwable) {
                if (throwable instanceof Annotation annotation) {
                    log.info("annotation : {}",annotation.annotationType().getSimpleName());
                    if (annotation instanceof Deprecated deprecated) {
                        log.info("deprecated : {}",deprecated.since());
                    }
                }
            } finally {
                //noinspection DuplicateCondition,ConstantValue
                if (false) {
                    //noinspection DuplicateCondition,ConstantValue
                    if (false) {
                        //noinspection DuplicateCondition,ConstantValue
                        if (false) {
                            //noinspection DuplicateCondition,ConstantValue
                            if (false) {
                                log.error("吔屎啦你");
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

}
