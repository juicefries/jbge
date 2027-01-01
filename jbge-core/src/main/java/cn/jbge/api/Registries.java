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

import cn.jbge.block.Block;
import cn.jbge.block.BlockGroup;
import cn.jbge.block.BlockModel;
import cn.jbge.block.BlockStateGroup;
import cn.jbge.language.LanguageProvider;
import cn.jbge.language.LanguageType;
import cn.jbge.world.DimensionType;
import io.github.juicefries.fct.sign.Uninitialized;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * <h2>Registries</h2>
 *
 * <p>
 *     Central holder of the registry keys and the root registry used by JBGE.
 *     <br>
 *     Every top-level registry is a child of {@link #ROOT}; the static keys are
 *     created and registered during class initialization.
 *     <br>
 *     The {@link #childToRootRegistry(Identifier)} and
 *     {@link #childToRootRegistry(String)} helpers create a new child registry
 *     key, register it in the root registry and return it.
 *     <br>
 *     Some registry keys are declared without an initializer and assigned in the
 *     static initializer. This only keeps their declarations short; it does not
 *     change the initialization order or behavior.
 * </p>
 *
 * @author juicefries
 * @since 0.0.4
 * @version 1.0
 * @see RegistryKey
 * @see Identifier
 */
public final class Registries implements Uninitialized {

    /**
     * Registry root key.
     * @since 0.0.1
     * @see RegistryKey
     */
    public final static RegistryKey<RegistryKey<?>> ROOT = RegistryKey.build(identifier("root"),null);

    /**
     * Block registry.
     * @since 0.0.4
     * @see RegistryKey
     * @see Block
     */
    public final static RegistryKey<Block> BLOCK = childToRootRegistry("block");

    /**
     * Block group registry.
     * @since 0.0.4
     * @see RegistryKey
     * @see BlockGroup
     */
    public final static RegistryKey<BlockGroup> BLOCK_GROUP = childToRootRegistry("block_group");

    /**
     * Block state group registry.
     * <br>
     * Assigned in the static initializer to keep the declaration short.
     * @since 0.0.4
     * @see RegistryKey
     * @see BlockStateGroup
     */
    public final static RegistryKey<BlockStateGroup> BLOCK_STATE_GROUP;

    /**
     * Language type registry.
     * @since 0.0.4
     * @see RegistryKey
     * @see LanguageType
     */
    public final static RegistryKey<LanguageType> LANGUAGE_TYPE = childToRootRegistry("language_type");

    /**
     * Language provider registry.
     * <br>
     * Assigned in the static initializer to keep the declaration short.
     * @since 0.0.4
     * @see RegistryKey
     * @see LanguageProvider
     */
    public final static RegistryKey<LanguageProvider> LANGUAGE_PROVIDER;

    /**
     * Invoke the registry.
     * @since 0.0.4
     * @see RegistryKey
     * @see Invoke
     */
    public final static RegistryKey<Invoke> INVOKE = childToRootRegistry("invoke");

    /**
     * Block model registry.
     * @since 0.0.4
     * @see RegistryKey
     * @see BlockModel
     */
    public final static RegistryKey<BlockModel> BLOCK_MODEL = childToRootRegistry("block_model");

    public final static RegistryKey<DimensionType> DIMENSION_TYPE = childToRootRegistry("dimension_type");

    static {
        BLOCK_STATE_GROUP = childToRootRegistry("block_state_group");
        LANGUAGE_PROVIDER = childToRootRegistry("language_provider");
    }


    /**
     * <h2>childToRootRegistry</h2>
     *
     * <p>
     *     Creates a child registry key under {@link #ROOT} for the given
     *     identifier and registers it in the root registry.
     * </p>
     *
     * @param identifier the registry identifier, cannot be {@code null}
     * @param <T> the type stored in the registry
     * @return the newly created child registry key
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see #childToRootRegistry(String)
     * @see RegistryKey
     */
    @Contract("null -> fail")
    public static <T> @NonNull RegistryKey<T> childToRootRegistry(Identifier identifier) throws NullPointerException {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        RegistryKey<T> registry = RegistryKey.build(identifier,ROOT);
        ROOT.register(identifier,registry);
        return registry;
    }


    /**
     * <h2>childToRootRegistry</h2>
     *
     * <p>
     *     Creates a child registry key under {@link #ROOT} for a path in the
     *     default namespace and registers it in the root registry.
     *     <br>
     *     This overload converts {@code path} with
     *     {@link Identifier#withDefaultNamespace(String)} and delegates to
     *     {@link #childToRootRegistry(Identifier)}.
     * </p>
     *
     * @param path the registry path in the default namespace, cannot be {@code null}
     * @param <T> the type stored in the registry
     * @return the newly created child registry key
     * @throws NullPointerException if {@code path} is {@code null}
     * @since 0.0.4
     * @see #childToRootRegistry(Identifier)
     * @see RegistryKey
     */
    @Contract("null -> fail")
    public static <T> @NonNull RegistryKey<T> childToRootRegistry(String path) throws NullPointerException {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        return childToRootRegistry(identifier(path));
    }

    @Contract("null -> fail")
    private static @NonNull Identifier identifier(String path) {
        if (path == null) {
            throw new NullPointerException("path is null!");
        }
        return Identifier.withDefaultNamespace(path);
    }

    private Registries() {

    }

}
