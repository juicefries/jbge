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

package cn.jbge.block;

import cn.jbge.api.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * <h2>BlockModelBuilder</h2>
 *
 * <p>
 *     A public, experimental builder for assembling {@link BlockModel} instances
 *     at runtime without reading a model file.
 *     <br>
 *     The builder mirrors the data of a model definition: texture definitions,
 *     declared texture variables and their assignments, elements and variants.
 *     Calling {@link #build()} validates the assembled data with the same rules
 *     used for file-loaded models, then returns an immutable model.
 *     <br>
 *     Textures and variables not used by any face may be left unresolved;
 *     every texture assignment and every face variable reference must resolve
 *     when the model is built.
 *     <br>
 *     This API is experimental and may change in future versions.
 * </p>
 *
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @since 0.0.4
 * @version 1.0
 * @see BlockModel
 * @see BlockModel#builder(Identifier)
 * @see BlockModel.TextureDefinition
 * @see BlockModel.Element
 */
@ApiStatus.Experimental
public final class BlockModelBuilder {

    private final Identifier identifier;
    private String modelSource = "custom";
    private final Map<String, BlockModel.TextureDefinition> textures = new LinkedHashMap<>();
    private final Set<String> declaredVariables = new LinkedHashSet<>();
    private final Map<String, String> assignments = new LinkedHashMap<>();
    private final List<BlockModel.Element> elements = new ArrayList<>();
    private final Map<String, BlockModelBuilder> variants = new LinkedHashMap<>();

    /**
     * <h2>BlockModelBuilder</h2>
     *
     * <p>
     *     Creates an empty builder for a runtime-constructed model. The initial
     *     model source is {@code custom}.
     * </p>
     *
     * @param identifier the model identifier, cannot be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     */
    public BlockModelBuilder(@NotNull Identifier identifier) {
        this.identifier = Objects.requireNonNull(identifier, "identifier");
    }

    /**
     * <h2>of</h2>
     *
     * <p>
     *     Returns an empty, immutable model for the given identifier directly,
     *     analogous to {@code Map.of} and {@code List.of}.
     *     <br>
     *     This is a shortcut for {@code new BlockModelBuilder(identifier).build()}
     *     and is convenient for blocks that need no visible model, such as air.
     * </p>
     *
     * @param identifier the model identifier, cannot be {@code null}
     * @return an empty block model
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see BlockModel#of(Identifier)
     */
    public static @NotNull BlockModel of(@NotNull Identifier identifier) {
        return BlockModel.of(identifier);
    }

    /**
     * <h2>modelSource</h2>
     *
     * <p>
     *     Sets the raw model source metadata stored in the built model.
     *     <br>
     *     The builder does not load this source; all model data is supplied
     *     directly to the builder.
     * </p>
     *
     * @param modelSource the raw model source, cannot be {@code null} or blank
     * @return this builder
     * @throws NullPointerException if {@code modelSource} is {@code null}
     * @throws IllegalArgumentException if {@code modelSource} is blank
     * @since 0.0.4
     */
    public BlockModelBuilder modelSource(@NotNull String modelSource) {
        Objects.requireNonNull(modelSource, "modelSource");
        if (modelSource.isBlank()) {
            throw new IllegalArgumentException("modelSource is blank!");
        }
        this.modelSource = modelSource;
        return this;
    }

    /**
     * <h2>texture</h2>
     *
     * <p>
     *     Adds or replaces a texture definition, keyed by its name.
     * </p>
     *
     * @param definition the texture definition, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code definition} is {@code null}
     * @since 0.0.4
     */
    public BlockModelBuilder texture(@NotNull BlockModel.TextureDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        textures.put(definition.name(), definition);
        return this;
    }

    /**
     * <h2>texture</h2>
     *
     * <p>
     *     Adds or replaces a texture definition under the given name.
     * </p>
     *
     * @param name the texture name used by variable references, cannot be {@code null} or blank
     * @param path the namespace and path of the texture folder, cannot be {@code null}
     * @param type the semantic texture type, cannot be {@code null} or blank
     * @param texture the texture file name without extension, cannot be {@code null} or blank
     * @return this builder
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if the name, type or file name is blank
     * @since 0.0.4
     */
    public BlockModelBuilder texture(@NotNull String name, @NotNull Identifier path,
                              @NotNull String type, @NotNull String texture) {
        return texture(new BlockModel.TextureDefinition(name, path, type, texture));
    }

    /**
     * <h2>textures</h2>
     *
     * <p>
     *     Adds or replaces all supplied texture definitions. Each map key must
     *     equal the corresponding definition's name.
     * </p>
     *
     * @param textures the texture definitions keyed by texture name, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code textures} or any entry is {@code null}
     * @throws IllegalArgumentException if a map key does not match the definition name
     * @since 0.0.4
     */
    public BlockModelBuilder textures(@NotNull Map<String, BlockModel.TextureDefinition> textures) {
        Objects.requireNonNull(textures, "textures");
        for (Map.Entry<String, BlockModel.TextureDefinition> entry : textures.entrySet()) {
            String name = Objects.requireNonNull(entry.getKey(), "texture name");
            BlockModel.TextureDefinition definition = Objects.requireNonNull(entry.getValue(), "definition");
            if (!name.equals(definition.name())) {
                throw new IllegalArgumentException("Texture map key '" + name + "' does not match definition name '" + definition.name() + "'!");
            }
            this.textures.put(name, definition);
        }
        return this;
    }

    /**
     * <h2>textureVariable</h2>
     *
     * <p>
     *     Declares a texture variable without assigning it explicitly. It can
     *     still resolve through the default {@code all} assignment, or remain
     *     unresolved when no face references it.
     * </p>
     *
     * @param variable the variable name without {@code #}, cannot be {@code null} or blank
     * @return this builder
     * @throws NullPointerException if {@code variable} is {@code null}
     * @throws IllegalArgumentException if {@code variable} is blank
     * @since 0.0.4
     */
    public BlockModelBuilder textureVariable(@NotNull String variable) {
        Objects.requireNonNull(variable, "variable");
        if (variable.isBlank()) {
            throw new IllegalArgumentException("Texture variable name must not be blank!");
        }
        declaredVariables.add(variable);
        return this;
    }

    /**
     * <h2>textureVariable</h2>
     *
     * <p>
     *     Declares a texture variable and assigns it to a texture reference.
     *     <br>
     *     Assigning {@code all} provides the default reference for declared
     *     variables without an explicit assignment.
     * </p>
     *
     * @param variable the variable name without {@code #}, cannot be {@code null} or blank
     * @param reference the texture reference including the leading {@code #}, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if {@code variable} is blank or {@code reference} is not a valid {@code #texture} reference
     * @since 0.0.4
     */
    public BlockModelBuilder textureVariable(@NotNull String variable, @NotNull String reference) {
        Objects.requireNonNull(variable, "variable");
        Objects.requireNonNull(reference, "reference");
        if (variable.isBlank()) {
            throw new IllegalArgumentException("Texture variable name must not be blank!");
        }
        if (!reference.startsWith("#") || reference.length() == 1) {
            throw new IllegalArgumentException("Texture variable '" + variable + "' must reference a texture with '#': " + reference);
        }
        declaredVariables.add(variable);
        assignments.put(variable, reference);
        return this;
    }

    /**
     * <h2>textureVariables</h2>
     *
     * <p>
     *     Declares all supplied texture variables without assignments.
     * </p>
     *
     * @param variables the variable names without {@code #}, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code variables} or any variable is {@code null}
     * @throws IllegalArgumentException if any variable is blank
     * @since 0.0.4
     */
    public BlockModelBuilder textureVariables(@NotNull Collection<String> variables) {
        Objects.requireNonNull(variables, "variables");
        for (String variable : variables) {
            textureVariable(variable);
        }
        return this;
    }

    /**
     * <h2>element</h2>
     *
     * <p>
     *     Appends one element to the model.
     * </p>
     *
     * @param element the element, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code element} is {@code null}
     * @since 0.0.4
     */
    public BlockModelBuilder element(@NotNull BlockModel.Element element) {
        Objects.requireNonNull(element, "element");
        elements.add(element);
        return this;
    }

    /**
     * <h2>elements</h2>
     *
     * <p>
     *     Appends all supplied elements in iteration order.
     * </p>
     *
     * @param elements the elements, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code elements} or any element is {@code null}
     * @since 0.0.4
     */
    public BlockModelBuilder elements(@NotNull Collection<? extends BlockModel.Element> elements) {
        Objects.requireNonNull(elements, "elements");
        for (BlockModel.Element element : elements) {
            element(element);
        }
        return this;
    }

    /**
     * <h2>variant</h2>
     *
     * <p>
     *     Adds or replaces a variant builder. The variant builder must use the
     *     same identifier as this builder and must not define nested variants.
     * </p>
     *
     * @param name the variant name, cannot be {@code null} or blank
     * @param variant the variant builder, cannot be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code name} or {@code variant} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank or the identifier differs
     * @since 0.0.4
     */
    public BlockModelBuilder variant(@NotNull String name, @NotNull BlockModelBuilder variant) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(variant, "variant");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Variant name must not be blank!");
        }
        if (!identifier.equals(variant.identifier)) {
            throw new IllegalArgumentException("Variant identifier '" + variant.identifier + "' must match parent model identifier '" + identifier + "'!");
        }
        variants.put(name, variant);
        return this;
    }

    /**
     * <h2>build</h2>
     *
     * <p>
     *     Builds an immutable model from the assembled data.
     *     <br>
     *     Variants are built recursively; nested variants are rejected.
     *     <br>
     *     The builder can still be modified after building; previously built
     *     models are not affected.
     * </p>
     *
     * @return the built block model
     * @throws IllegalArgumentException if a texture assignment is invalid, a face references an unresolved variable, or a variant contains nested variants
     * @since 0.0.4
     * @see BlockModel
     */
    public BlockModel build() {
        Map<String, BlockModel> builtVariants = new LinkedHashMap<>();
        for (Map.Entry<String, BlockModelBuilder> entry : variants.entrySet()) {
            builtVariants.put(entry.getKey(), entry.getValue().buildVariant(entry.getKey()));
        }
        return new BlockModel(identifier, modelSource, textures, declaredVariables, assignments, elements, null, builtVariants);
    }

    private BlockModel buildVariant(String name) {
        if (!variants.isEmpty()) {
            throw new IllegalArgumentException("Nested variants are not supported: variants." + name + ".variants");
        }
        return new BlockModel(identifier, modelSource, textures, declaredVariables, assignments, elements, name, Map.of());
    }
}
