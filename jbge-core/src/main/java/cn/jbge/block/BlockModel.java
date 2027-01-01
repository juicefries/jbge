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
import cn.jbge.api.Registrable;
import cn.jbge.world.Section;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import io.github.juicefries.fct.sign.ApiSign;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

/**
 * <h2>A block model resolved from JSON resources.</h2>
 *
 * <p>
 *     A block definition is read from {@code /assets/<namespace>/block/<path>.json}.
 *     Its {@code model_source} either points to a pure model in
 *     {@code /assets/<namespace>/models/block/<path>.json} using a
 *     {@code <namespace>:models/<path>} identifier, points to another block
 *     using a {@code <namespace>:block/<path>} identifier, or is {@code custom}.
 *     <br>
 *     A model declares texture variables and elements; a block fills in texture
 *     definitions and variable references. {@code all} is used as the default
 *     value for every declared variable that has no explicit value.
 *     <br>
 *     Elements follow the Minecraft box format: {@code from}, {@code to},
 *     optional {@code rotation}, and {@code faces} with optional UV, cull face,
 *     rotation and tint index. Coordinates are floats in block units, so
 *     {@code 0} to {@code 1} covers one block; coordinates outside that range
 *     extend beyond the block. UV coordinates are normalized floats, where
 *     {@code 0} to {@code 1} covers the whole texture.
 *     <br>
 *     A block definition may contain {@code variants}, an object keyed by
 *     variant name. Each value is another model definition object using the same
 *     keys as a model file: {@code model_source}, {@code textures},
 *     {@code texture_variable} and {@code elements}. Variants are independent
 *     models and do not implicitly inherit the base model. Set their
 *     {@code model_source} to reuse another model source or block model.
 *     <br>
 *     Block models, their variants and all nested model data records are
 *     serializable.
 * </p>
 *
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @version 1.0
 * @since 0.0.4
 * @see Identifier
 * @see Element
 * @see TextureDefinition
 */
@ApiSign.ReadOnly(since = "0.0.4")
public final class BlockModel implements Registrable<BlockModel>,Serializable {

    /**
     * Serialization version UID.
     */
    @Serial
    private final static long serialVersionUID = 0x1B001L;

    public final static int MAXIMUM_RANGE_DIAMETER = (Section.SECTION_DIAMETER / 3) + 1;
    public final static int MAXIMUM_RANGE = MAXIMUM_RANGE_DIAMETER * MAXIMUM_RANGE_DIAMETER * MAXIMUM_RANGE_DIAMETER;

    private static final String DEFAULT_MODEL_SOURCE = "jbge:models/empty";
    private static final Set<String> DIRECTIONS = Set.of("north", "south", "east", "west", "up", "down");

    /**
     * The identifier of this model, or of the block definition it was loaded from.
     *
     * @since 0.0.4
     */
    public final Identifier identifier;

    /**
     * The raw {@code model_source} of the loaded definition.
     *
     * @since 0.0.4
     */
    public final String modelSource;

    /**
     * Texture definitions by their name in the {@code textures} map.
     *
     * @since 0.0.4
     */
    public final Map<String, TextureDefinition> textures;

    /**
     * Names declared by the model's {@code texture_variable} entries.
     *
     * @since 0.0.4
     */
    public final Set<String> textureVariables;

    /**
     * Resolved variable references, including values inherited from {@code all}.
     *
     * @since 0.0.4
     */
    public final Map<String, String> resolvedTextureVariables;

    /**
     * The resolved box elements of this model.
     *
     * @since 0.0.4
     */
    public final List<Element> elements;

    /**
     * Alternative models of this block keyed by variant name. Empty for models
     * loaded directly from a source and for the variants themselves.
     *
     * @since 0.0.4
     */
    public final Map<String, BlockModel> variants;

    /**
     * The variant name of this model, or {@code null} when this is the base model.
     *
     * @since 0.0.4
     */
    public final @Nullable String variantName;

    private BlockModel(Identifier identifier, String modelSource, @NonNull ModelState state, boolean requireFaceVariables,
                       @Nullable String variantName, @NotNull Map<String, BlockModel> variants) {
        this.identifier = identifier;
        this.modelSource = modelSource;
        this.variantName = variantName;
        this.variants = Collections.unmodifiableMap(new LinkedHashMap<>(variants));
        this.textures = Collections.unmodifiableMap(new LinkedHashMap<>(state.textures));
        this.textureVariables = Collections.unmodifiableSet(new LinkedHashSet<>(state.declaredVariables));
        validateTextureReferences(state);
        this.elements = List.copyOf(state.elements);

        Map<String, String> resolved = new LinkedHashMap<>();
        String all = state.assignments.get("all");
        for (String variable : state.declaredVariables) {
            String reference = state.assignments.get(variable);
            if (reference == null) {
                reference = all;
            }
            if (reference != null) {
                resolved.put(variable, reference);
            }
        }
        this.resolvedTextureVariables = Collections.unmodifiableMap(resolved);
        if (requireFaceVariables) {
            validateFaceVariables();
        }
    }

    /**
     * <h2>BlockModel</h2>
     *
     * <p>
     *     Creates a runtime-constructed model from already assembled model data.
     *     <br>
     *     This constructor is package-private and is intended for use by
     *     {@link BlockModelBuilder}.
     *     <br>
     *     Texture references and face texture variables are validated in the
     *     same way as for models loaded from files.
     * </p>
     *
     * @param identifier the model identifier, cannot be {@code null}
     * @param modelSource the raw model source, cannot be {@code null}
     * @param textures the texture definitions keyed by texture name, cannot be {@code null}
     * @param declaredVariables the declared texture variable names, cannot be {@code null}
     * @param assignments the texture variable assignments, cannot be {@code null}
     * @param elements the model elements, cannot be {@code null}
     * @param variantName the variant name, or {@code null} for a base model
     * @param variants the variants keyed by variant name, cannot be {@code null}
     * @throws NullPointerException if a required collection or identifier is {@code null}
     * @throws IllegalArgumentException if texture references or face variables are invalid
     * @since 0.0.4
     * @see BlockModelBuilder
     */
    BlockModel(@NotNull Identifier identifier, @NotNull String modelSource,
               @NotNull Map<String, TextureDefinition> textures,
               @NotNull Set<String> declaredVariables,
               @NotNull Map<String, String> assignments,
               @NotNull List<Element> elements,
               @Nullable String variantName,
               @NotNull Map<String, BlockModel> variants) {
        this(Objects.requireNonNull(identifier, "identifier"),
                Objects.requireNonNull(modelSource, "modelSource"),
                stateOf(textures, declaredVariables, assignments, elements),
                true,
                variantName,
                Objects.requireNonNull(variants, "variants"));
    }

    private static @NotNull ModelState stateOf(@NotNull Map<String, TextureDefinition> textures,
                                                @NotNull Set<String> declaredVariables,
                                                @NotNull Map<String, String> assignments,
                                                @NotNull List<Element> elements) {
        requireNonNull(textures, "textures");
        requireNonNull(declaredVariables, "declaredVariables");
        requireNonNull(assignments, "assignments");
        requireNonNull(elements, "elements");
        ModelState state = new ModelState();
        for (Map.Entry<String, TextureDefinition> entry : textures.entrySet()) {
            requireNonNull(entry.getKey(), "texture name");
            requireNonNull(entry.getValue(), "texture definition");
            state.textures.put(entry.getKey(), entry.getValue());
        }
        for (String variable : declaredVariables) {
            requireNonNull(variable, "texture variable");
            state.declaredVariables.add(variable);
        }
        for (Map.Entry<String, String> entry : assignments.entrySet()) {
            requireNonNull(entry.getKey(), "texture variable");
            requireNonNull(entry.getValue(), "texture reference");
            state.assignments.put(entry.getKey(), entry.getValue());
        }
        for (Element element : elements) {
            requireNonNull(element, "element");
            state.elements.add(element);
        }
        return state;
    }

    /**
     * <h2>builder</h2>
     *
     * <p>
     *     Creates an experimental builder for a model constructed at runtime.
     *     The builder API may change in future versions.
     * </p>
     *
     * @param identifier the model identifier, cannot be {@code null}
     * @return a new model builder
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see BlockModelBuilder
     */
    @ApiStatus.Experimental
    public static @NotNull BlockModelBuilder builder(@NotNull Identifier identifier) {
        return new BlockModelBuilder(identifier);
    }

    /**
     * <h2>of</h2>
     *
     * <p>
     *     Returns an empty, immutable model for the given identifier.
     *     <br>
     *     The model has no textures, texture variables, elements or variants;
     *     it is suitable for blocks that do not need a visible model, such as air.
     *     Its model source is {@code custom}.
     * </p>
     *
     * @param identifier the model identifier, cannot be {@code null}
     * @return an empty block model
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see #builder(Identifier)
     */
    public static @NotNull BlockModel of(@NotNull Identifier identifier) {
        return builder(identifier).build();
    }

    /**
     * Loads the block model defined by the block identifier's file:
     * {@code /assets/<namespace>/block/<path>.json}.
     *
     * <p>
     *     If the block definition file does not exist, an empty model is returned.
     *     A missing {@code model_source} falls back to {@code jbge:models/empty}.
     * </p>
     *
     * @param identifier the block identifier, cannot be {@code null}
     * @return the resolved block model
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @throws IllegalArgumentException if a model file is missing from an explicit
     *         source, malformed, or contains invalid references
     * @since 0.0.4
     */
    public static @NotNull BlockModel loadFromFile(@NotNull Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        String resource = "/assets/" + identifier.id() + "/block/" + identifier.path() + ".json";
        if (BlockModel.class.getResource(resource) == null) {
            return new BlockModel(identifier, DEFAULT_MODEL_SOURCE, new ModelState(), true, null, Map.of());
        }
        RawModel raw = readRaw(resource);
        String source = raw.modelSource == null ? DEFAULT_MODEL_SOURCE : raw.modelSource;
        Set<String> visiting = new HashSet<>();
        visiting.add(resource);
        ModelState state = applyRaw(raw, visiting);
        Map<String, BlockModel> variants = resolveVariants(identifier, raw);
        return new BlockModel(identifier, source, state, true, null, variants);
    }

    /**
     * Loads a model directly from a {@code model_source} identifier.
     *
     * <p>
     *     The source must use the {@code models/} or {@code block/} prefix inside
     *     its path. {@code custom} is not a file and cannot be loaded directly.
     * </p>
     *
     * @param modelSource the model source identifier, cannot be {@code null} or blank
     * @return the resolved model
     * @throws NullPointerException if {@code modelSource} is {@code null}
     * @throws IllegalArgumentException if the source is malformed, missing, or invalid
     * @since 0.0.4
     */
    public static @NotNull BlockModel loadFromSource(@NotNull String modelSource) {
        if (modelSource == null) {
            throw new NullPointerException("modelSource is null!");
        }
        if (modelSource.isBlank()) {
            throw new IllegalArgumentException("modelSource is blank!");
        }
        if ("custom".equals(modelSource)) {
            throw new IllegalArgumentException("'custom' can only be used as a model_source inside a model file!");
        }
        Identifier id = readIdentifier(modelSource, "model source");
        ModelState state = resolveSource(modelSource, new HashSet<>());
        boolean requireFaces = id.path().startsWith("block/");
        return new BlockModel(id, modelSource, state, requireFaces, null, Map.of());
    }

    /**
     * Returns the identifier of this model.
     *
     * @return the model identifier
     * @since 0.0.4
     */
    @Override
    public @NotNull Identifier getIdentifier() {
        return identifier;
    }

    @Override
    public BlockModel quote() {
        return this;
    }

    /**
     * Returns a texture definition by its name.
     *
     * @param name the name from the {@code textures} map
     * @return the texture definition, or {@code null} if absent
     * @throws NullPointerException if {@code name} is {@code null}
     * @since 0.0.4
     */
    public @Nullable TextureDefinition getTexture(@NotNull String name) {
        requireNonNull(name, "name");
        return textures.get(name);
    }

    /**
     * Returns the texture definition resolved for a texture variable, already
     * taking the {@code all} fallback into account.
     *
     * @param variable the variable name without {@code #}
     * @return the texture definition, or {@code null} if the variable is unresolved
     * @throws NullPointerException if {@code variable} is {@code null}
     * @since 0.0.4
     */
    public @Nullable TextureDefinition getTextureForVariable(@NotNull String variable) {
        requireNonNull(variable, "variable");
        String reference = resolvedTextureVariables.get(variable);
        if (reference == null) {
            return null;
        }
        return textures.get(reference.substring(1));
    }

    /**
     * Returns the texture definition resolved for a face's {@code #variable} reference.
     *
     * @param face the face whose texture should be resolved
     * @return the texture definition, or {@code null} if unresolved
     * @throws NullPointerException if {@code face} is {@code null}
     * @since 0.0.4
     */
    public @Nullable TextureDefinition getFaceTexture(@NotNull Face face) {
        requireNonNull(face, "face");
        return getTextureForVariable(face.variableName());
    }

    /**
     * Returns an unmodifiable copy of the model elements.
     *
     * @return the model elements
     * @since 0.0.4
     */
    public @NotNull List<Element> getElements() {
        return elements;
    }

    /**
     * Returns a named alternative model of this block.
     *
     * @param name the variant name from the {@code variants} object
     * @return the variant model, or {@code null} if no variant has that name
     * @throws NullPointerException if {@code name} is {@code null}
     * @since 0.0.4
     */
    public @Nullable BlockModel getVariant(@NotNull String name) {
        requireNonNull(name, "name");
        return variants.get(name);
    }

    /**
     * Returns whether this block defines a variant with the given name.
     *
     * @param name the variant name
     * @return {@code true} when the variant exists
     * @throws NullPointerException if {@code name} is {@code null}
     * @since 0.0.4
     */
    public boolean hasVariant(@NotNull String name) {
        requireNonNull(name, "name");
        return variants.containsKey(name);
    }

    /**
     * Returns an unmodifiable view of all variants of this block, in declaration
     * order.
     *
     * @return the variants keyed by variant name
     * @since 0.0.4
     */
    public @NotNull Map<String, BlockModel> getVariants() {
        return variants;
    }

    /**
     * A texture file declaration from the {@code textures} map.
     *
     * @param name the key used to reference this texture in variable values
     * @param path the namespace and path of the texture folder
     * @param type the semantic texture type, such as {@code base} or {@code normal}
     * @param texture the texture file name without extension
     * @since 0.0.4
     */
    public record TextureDefinition(@NotNull String name, @NotNull Identifier path, @NotNull String type, @NotNull String texture) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B002L;

        public TextureDefinition {
            requireNonNull(name, "name");
            requireNonNull(path, "path");
            requireNonNull(type, "type");
            requireNonNull(texture, "texture");
            if (name.isBlank() || type.isBlank() || texture.isBlank()) {
                throw new IllegalArgumentException("Texture name, type and file name must not be blank!");
            }
        }

        /**
         * Returns the PNG resource path of this texture.
         *
         * @return the resource path, for example {@code /assets/jbge/textures/block/base/grass_top.png}
         * @since 0.0.4
         */
        public @NotNull String resourcePath() {
            return "/assets/" + path.id() + "/textures/" + path.path() + "/" + texture + ".png";
        }
    }

    /**
     * A three-dimensional vector used for element coordinates, origins and UV data.
     *
     * @param x the x component
     * @param y the y component
     * @param z the z component
     * @since 0.0.4
     */
    public record Vec3(float x, float y, float z) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B003L;

        public Vec3 {
            requireFinite(x, "x");
            requireFinite(y, "y");
            requireFinite(z, "z");
        }
    }

    /**
     * A four-component UV rectangle in normalized texture coordinates, where
     * {@code 0} to {@code 1} covers the whole texture.
     *
     * @param u1 the first U coordinate
     * @param v1 the first V coordinate
     * @param u2 the second U coordinate
     * @param v2 the second V coordinate
     * @since 0.0.4
     */
    public record UV(float u1, float v1, float u2, float v2) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B004L;

        public UV {
            requireFinite(u1, "u1");
            requireFinite(v1, "v1");
            requireFinite(u2, "u2");
            requireFinite(v2, "v2");
        }
    }

    /**
     * A Minecraft-style element rotation around an origin on one axis.
     *
     * @param origin the rotation origin
     * @param axis the rotation axis, one of {@code x}, {@code y} or {@code z}
     * @param angle the rotation angle in degrees
     * @param rescale whether the element is rescaled to keep its footprint
     * @since 0.0.4
     */
    public record Rotation(@NotNull Vec3 origin, @NotNull String axis, float angle, boolean rescale) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B005L;

        public Rotation {
            requireNonNull(origin, "origin");
            requireNonNull(axis, "axis");
            if (!axis.equals("x") && !axis.equals("y") && !axis.equals("z")) {
                throw new IllegalArgumentException("Rotation axis must be x, y or z: " + axis);
            }
            validateCoordinate(origin.x(), "rotation origin x");
            validateCoordinate(origin.y(), "rotation origin y");
            validateCoordinate(origin.z(), "rotation origin z");
            requireFinite(angle, "angle");
        }
    }

    /**
     * A face of an element.
     *
     * @param uv the optional UV rectangle
     * @param texture the texture variable reference, including the leading {@code #}
     * @param cullface the optional cull face direction
     * @param rotation the UV rotation, one of 0, 90, 180 or 270
     * @param tintIndex the tint index, or -1 when not tinted
     * @since 0.0.4
     */
    public record Face(@Nullable UV uv, @NotNull String texture, @Nullable String cullface, int rotation, int tintIndex) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B006L;

        public Face {
            requireNonNull(texture, "texture");
            if (!texture.startsWith("#") || texture.length() == 1) {
                throw new IllegalArgumentException("Face texture must reference a variable with '#': " + texture);
            }
            if (cullface != null && !DIRECTIONS.contains(cullface)) {
                throw new IllegalArgumentException("Invalid cullface: " + cullface);
            }
            if (rotation != 0 && rotation != 90 && rotation != 180 && rotation != 270) {
                throw new IllegalArgumentException("Face rotation must be 0, 90, 180 or 270: " + rotation);
            }
        }

        /**
         * Returns the texture variable name without the leading {@code #}.
         *
         * @return the variable name
         * @since 0.0.4
         */
        public @NotNull String variableName() {
            return texture.substring(1);
        }
    }

    /**
     * A model box with faces, optional rotation and lighting settings.
     *
     * @param from the minimum corner in block units, where 0 to 1 covers one block
     * @param to the maximum corner in block units, where 0 to 1 covers one block
     * @param rotation the optional element rotation
     * @param faces the faces of the box, keyed by direction name
     * @param shade whether the element receives directional shading
     * @param lightEmission the light emission level, or 0 for none
     * @since 0.0.4
     */
    public record Element(@NotNull Vec3 from, @NotNull Vec3 to, @Nullable Rotation rotation,
                          @NotNull Map<String, Face> faces, boolean shade, int lightEmission) implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B007L;

        public Element {
            requireNonNull(from, "from");
            requireNonNull(to, "to");
            requireNonNull(faces, "faces");
            if (from.x() > to.x() || from.y() > to.y() || from.z() > to.z()) {
                throw new IllegalArgumentException("Element 'from' must not be greater than 'to' on any axis!");
            }
            if (lightEmission < 0) {
                throw new IllegalArgumentException("Element light_emission must not be negative: " + lightEmission);
            }
            validateCoordinate(from.x(), "from.x");
            validateCoordinate(from.y(), "from.y");
            validateCoordinate(from.z(), "from.z");
            validateCoordinate(to.x(), "to.x");
            validateCoordinate(to.y(), "to.y");
            validateCoordinate(to.z(), "to.z");
            faces = Collections.unmodifiableMap(new LinkedHashMap<>(faces));
        }
    }

    private static void validateTextureReferences(ModelState state) {
        for (Map.Entry<String, String> assignment : state.assignments.entrySet()) {
            String reference = assignment.getValue();
            if (reference == null || !reference.startsWith("#") || reference.length() == 1) {
                throw new IllegalArgumentException("Texture variable '" + assignment.getKey() + "' must reference a texture with '#': " + reference);
            }
            if (!state.textures.containsKey(reference.substring(1))) {
                throw new IllegalArgumentException("Unknown texture '" + reference + "' referenced by variable '" + assignment.getKey() + "'!");
            }
        }
    }

    private void validateFaceVariables() {
        for (Element element : elements) {
            for (Map.Entry<String, Face> faceEntry : element.faces().entrySet()) {
                String variable = faceEntry.getValue().variableName();
                if (!resolvedTextureVariables.containsKey(variable)) {
                    throw new IllegalArgumentException("Unresolved texture variable '#" + variable + "' on face '" + faceEntry.getKey() + "'!");
                }
            }
        }
    }

    private static @NotNull String resolveResource(@NotNull String source) {
        Identifier id = readIdentifier(source, "model source");
        String path = id.path();
        if (path.startsWith("models/")) {
            String rest = path.substring("models/".length());
            if (rest.isEmpty()) {
                throw new IllegalArgumentException("Model source path is empty: " + source);
            }
            return "/assets/" + id.id() + "/models/block/" + rest + ".json";
        }
        if (path.startsWith("block/")) {
            String rest = path.substring("block/".length());
            if (rest.isEmpty()) {
                throw new IllegalArgumentException("Model source path is empty: " + source);
            }
            return "/assets/" + id.id() + "/block/" + rest + ".json";
        }
        throw new IllegalArgumentException("Unknown model source prefix: " + source + " (expected models/ or block/)");
    }

    private static @NotNull ModelState resolveSource(@NotNull String source, @NotNull Set<String> visiting) {
        String resource = resolveResource(source);
        if (!visiting.add(resource)) {
            throw new IllegalArgumentException("Circular model inheritance: " + resource);
        }
        try {
            RawModel raw = readRaw(resource);
            return applyRaw(raw, visiting);
        } finally {
            visiting.remove(resource);
        }
    }

    private static @NotNull ModelState applyRaw(@NotNull RawModel raw, @NotNull Set<String> visiting) {
        String source = raw.modelSource == null ? DEFAULT_MODEL_SOURCE : raw.modelSource;
        ModelState state;
        if ("custom".equals(source)) {
            state = new ModelState();
        } else {
            state = resolveSource(source, visiting);
        }
        state.textures.putAll(raw.textures);
        state.declaredVariables.addAll(raw.declaredVariables);
        state.assignments.putAll(raw.assignments);
        if (raw.elements != null) {
            state.elements = raw.elements;
        }
        return state;
    }

    private static @NotNull Map<String, BlockModel> resolveVariants(@NotNull Identifier identifier, @NotNull RawModel raw) {
        if (raw.variants.isEmpty()) {
            return Map.of();
        }
        Map<String, BlockModel> result = new LinkedHashMap<>();
        for (Map.Entry<String, RawModel> entry : raw.variants.entrySet()) {
            String name = entry.getKey();
            RawModel variant = entry.getValue();
            String source = variant.modelSource == null ? DEFAULT_MODEL_SOURCE : variant.modelSource;
            ModelState state = applyRaw(variant, new HashSet<>());
            result.put(name, new BlockModel(identifier, source, state, true, name, Map.of()));
        }
        return result;
    }

    private static @NotNull RawModel readRaw(@NotNull String resource) {
        InputStream input = BlockModel.class.getResourceAsStream(resource);
        if (input == null) {
            throw new IllegalArgumentException("Model file not found: " + resource);
        }
        try (input) {
            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                throw new IllegalArgumentException("Model file root must be a JSON object: " + resource);
            }
            return parseRaw(root.getAsJsonObject());
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read model file: " + resource, exception);
        } catch (JsonParseException exception) {
            throw new IllegalArgumentException("Invalid JSON in model file: " + resource, exception);
        }
    }

    private static @NotNull RawModel parseRaw(@NotNull JsonObject root) {
        RawModel raw = new RawModel();
        if (root.has("model_source")) {
            raw.modelSource = getString(root.get("model_source"), "model_source");
            if (raw.modelSource.isBlank()) {
                throw new IllegalArgumentException("model_source must not be blank!");
            }
        }
        if (root.has("textures")) {
            JsonObject textures = getObject(root.get("textures"), "textures");
            for (Map.Entry<String, JsonElement> entry : textures.entrySet()) {
                String name = entry.getKey();
                if (name.isBlank()) {
                    throw new IllegalArgumentException("Texture name must not be blank!");
                }
                JsonObject texture = getObject(entry.getValue(), "textures." + name);
                Identifier path = readIdentifier(getString(texture.get("path"), "textures." + name + ".path"), "texture path");
                String type = getString(texture.get("type"), "textures." + name + ".type");
                String file = getString(texture.get("texture"), "textures." + name + ".texture");
                raw.textures.put(name, new TextureDefinition(name, path, type, file));
            }
        }
        if (root.has("texture_variable")) {
            JsonArray variables = getArray(root.get("texture_variable"), "texture_variable");
            for (JsonElement element : variables) {
                if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                    String variable = element.getAsString();
                    validateVariableName(variable);
                    raw.declaredVariables.add(variable);
                } else if (element.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                        String variable = entry.getKey();
                        validateVariableName(variable);
                        String reference = getString(entry.getValue(), "texture_variable." + variable);
                        if (!reference.startsWith("#") || reference.length() == 1) {
                            throw new IllegalArgumentException("Texture variable '" + variable + "' must reference a texture with '#': " + reference);
                        }
                        raw.assignments.put(variable, reference);
                        raw.declaredVariables.add(variable);
                    }
                } else {
                    throw new IllegalArgumentException("texture_variable entries must be strings or objects!");
                }
            }
        }
        if (root.has("elements")) {
            JsonArray elements = getArray(root.get("elements"), "elements");
            List<Element> parsed = new ArrayList<>();
            for (JsonElement element : elements) {
                parsed.add(parseElement(getObject(element, "element")));
            }
            raw.elements = parsed;
        }
        if (root.has("variants")) {
            JsonObject variants = getObject(root.get("variants"), "variants");
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String name = entry.getKey();
                if (name.isBlank()) {
                    throw new IllegalArgumentException("Variant name must not be blank!");
                }
                JsonObject variantObject = getObject(entry.getValue(), "variants." + name);
                if (variantObject.has("variants")) {
                    throw new IllegalArgumentException("Nested variants are not supported: variants." + name + ".variants");
                }
                raw.variants.put(name, parseRaw(variantObject));
            }
        }
        return raw;
    }

    private static @NotNull Element parseElement(@NotNull JsonObject root) {
        Vec3 from = parseVec3(required(root, "from", "element.from"), "element.from");
        Vec3 to = parseVec3(required(root, "to", "element.to"), "element.to");
        Rotation rotation = null;
        if (root.has("rotation")) {
            JsonObject object = getObject(root.get("rotation"), "element.rotation");
            Vec3 origin = parseVec3(required(object, "origin", "element.rotation.origin"), "element.rotation.origin");
            String axis = getString(required(object, "axis", "element.rotation.axis"), "element.rotation.axis");
            float angle = getFloat(required(object, "angle", "element.rotation.angle"), "element.rotation.angle");
            boolean rescale = object.has("rescale") && getBoolean(object.get("rescale"), "element.rotation.rescale");
            rotation = new Rotation(origin, axis, angle, rescale);
        }
        Map<String, Face> faces = new LinkedHashMap<>();
        if (root.has("faces")) {
            JsonObject faceObject = getObject(root.get("faces"), "element.faces");
            for (Map.Entry<String, JsonElement> entry : faceObject.entrySet()) {
                String direction = entry.getKey();
                if (!DIRECTIONS.contains(direction)) {
                    throw new IllegalArgumentException("Invalid face direction: " + direction);
                }
                faces.put(direction, parseFace(getObject(entry.getValue(), "element.faces." + direction)));
            }
        }
        boolean shade = !root.has("shade") || getBoolean(root.get("shade"), "element.shade");
        int lightEmission = root.has("light_emission") ? getInt(root.get("light_emission"), "element.light_emission") : 0;
        return new Element(from, to, rotation, faces, shade, lightEmission);
    }

    private static @NotNull Face parseFace(@NotNull JsonObject root) {
        UV uv = null;
        if (root.has("uv")) {
            JsonArray array = getArray(root.get("uv"), "face.uv");
            if (array.size() != 4) {
                throw new IllegalArgumentException("face.uv must contain exactly 4 numbers!");
            }
            uv = new UV(getFloat(array.get(0), "face.uv[0]"), getFloat(array.get(1), "face.uv[1]"),
                    getFloat(array.get(2), "face.uv[2]"), getFloat(array.get(3), "face.uv[3]"));
        }
        String texture = getString(required(root, "texture", "face.texture"), "face.texture");
        String cullface = root.has("cullface") ? getString(root.get("cullface"), "face.cullface") : null;
        int rotation = root.has("rotation") ? getInt(root.get("rotation"), "face.rotation") : 0;
        int tintIndex = root.has("tintindex") ? getInt(root.get("tintindex"), "face.tintindex") : -1;
        return new Face(uv, texture, cullface, rotation, tintIndex);
    }

    private static @NotNull Vec3 parseVec3(@NotNull JsonElement element, @NotNull String name) {
        JsonArray array = getArray(element, name);
        if (array.size() != 3) {
            throw new IllegalArgumentException(name + " must contain exactly 3 numbers!");
        }
        return new Vec3(getFloat(array.get(0), name + "[0]"), getFloat(array.get(1), name + "[1]"),
                getFloat(array.get(2), name + "[2]"));
    }

    private static @NotNull JsonElement required(@NotNull JsonObject root, @NotNull String key, @NotNull String name) {
        if (!root.has(key)) {
            throw new IllegalArgumentException(name + " is required!");
        }
        return root.get(key);
    }

    private static @NotNull JsonObject getObject(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException(name + " must be a JSON object!");
        }
        return element.getAsJsonObject();
    }

    private static @NotNull JsonArray getArray(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonArray()) {
            throw new IllegalArgumentException(name + " must be a JSON array!");
        }
        return element.getAsJsonArray();
    }

    private static @NotNull String getString(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(name + " must be a JSON string!");
        }
        return element.getAsString();
    }

    private static float getFloat(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(name + " must be a JSON number!");
        }
        float value = element.getAsFloat();
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite!");
        }
        return value;
    }

    private static int getInt(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(name + " must be a JSON number!");
        }
        return element.getAsInt();
    }

    private static boolean getBoolean(@Nullable JsonElement element, @NotNull String name) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(name + " must be a JSON boolean!");
        }
        return element.getAsBoolean();
    }

    private static void validateVariableName(@NotNull String variable) {
        if (variable.isBlank()) {
            throw new IllegalArgumentException("Texture variable name must not be blank!");
        }
    }

    private static @NotNull Identifier readIdentifier(@NotNull String value, @NotNull String name) {
        int separator = value.indexOf(Identifier.DEFAULT_SEPARATOR);
        if (separator <= 0 || separator == value.length() - 1) {
            throw new IllegalArgumentException("Invalid " + name + " identifier: " + value);
        }
        return Identifier.withNamespace(value.substring(0, separator), value.substring(separator + 1));
    }

    private static void requireNonNull(@Nullable Object value, @NotNull String name) {
        if (value == null) {
            throw new NullPointerException(name + " is null!");
        }
    }

    private static void requireFinite(float value, @NotNull String name) {
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite!");
        }
    }

    private static void validateCoordinate(float value, @NotNull String name) {
        float half = MAXIMUM_RANGE_DIAMETER / 2.0f;
        float minimum = 0.5f - half;
        float maximum = 0.5f + half;
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(name + " is outside the allowed range [" + minimum + ", " + maximum + "]: " + value);
        }
    }

    private static final class RawModel implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B008L;

        private String modelSource;
        private final Map<String, TextureDefinition> textures = new LinkedHashMap<>();
        private final Set<String> declaredVariables = new LinkedHashSet<>();
        private final Map<String, String> assignments = new LinkedHashMap<>();
        private @Nullable List<Element> elements;
        private final Map<String, RawModel> variants = new LinkedHashMap<>();
    }

    private static final class ModelState implements Serializable {

        /**
         * Serialization version UID.
         */
        @Serial
        private final static long serialVersionUID = 0x1B009L;

        private final Map<String, TextureDefinition> textures = new LinkedHashMap<>();
        private final Set<String> declaredVariables = new LinkedHashSet<>();
        private final Map<String, String> assignments = new LinkedHashMap<>();
        private List<Element> elements = new ArrayList<>();

    }

}
