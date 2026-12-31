package cn.jbge.block;

import cn.jbge.api.Identifier;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockModelBuilderTest {

    private static final Identifier ID = Identifier.withDefaultNamespace("runtime_model");
    private static final Identifier TEXTURE_PATH = Identifier.withNamespace("jbge", "block/base");

    private static BlockModel.Face face(String variable) {
        return new BlockModel.Face(null, variable, null, 0, -1);
    }

    private static BlockModel.Element element(BlockModel.Face north) {
        return new BlockModel.Element(
                new BlockModel.Vec3(0.0f, 0.0f, 0.0f),
                new BlockModel.Vec3(1.0f, 1.0f, 1.0f),
                null,
                Map.of("north", north),
                true,
                0
        );
    }

    private static BlockModel.Element elementWithTop(BlockModel.Face up, BlockModel.Face north) {
        return new BlockModel.Element(
                new BlockModel.Vec3(0.0f, 0.0f, 0.0f),
                new BlockModel.Vec3(1.0f, 1.0f, 1.0f),
                null,
                Map.of(
                        "up", up,
                        "north", north
                ),
                true,
                0
        );
    }

    @Test
    void buildsModelFromAssembledData() {
        BlockModel model = BlockModel.builder(ID)
                .texture("side_tex", TEXTURE_PATH, "base", "grass_side")
                .texture("top_tex", TEXTURE_PATH, "base", "grass_top")
                .textureVariable("all", "#side_tex")
                .textureVariable("top", "#top_tex")
                .textureVariable("bottom")
                .element(elementWithTop(
                        new BlockModel.Face(new BlockModel.UV(0.0f, 0.0f, 1.0f, 1.0f), "#top", "up", 0, -1),
                        face("#bottom")))
                .build();

        assertEquals(ID, model.identifier);
        assertEquals("custom", model.modelSource);
        assertEquals(2, model.textures.size());
        assertEquals("grass_side", model.textures.get("side_tex").texture());
        assertEquals("grass_top", model.textures.get("top_tex").texture());
        assertTrue(model.textureVariables.containsAll(List.of("all", "top", "bottom")));
        assertEquals("#side_tex", model.resolvedTextureVariables.get("all"));
        assertEquals("#top_tex", model.resolvedTextureVariables.get("top"));
        assertEquals("#side_tex", model.resolvedTextureVariables.get("bottom"));
        assertEquals(1, model.elements.size());
        assertEquals("grass_top", model.getFaceTexture(model.elements.getFirst().faces().get("up")).texture());
        assertEquals("grass_side", model.getFaceTexture(model.elements.getFirst().faces().get("north")).texture());
        assertTrue(model.variants.isEmpty());
        assertNull(model.variantName);
    }

    @Test
    void supportsBulkMethodsAndCustomModelSource() {
        BlockModel source = BlockModel.builder(ID)
                .modelSource("runtime_source")
                .textures(Map.of("side_tex", new BlockModel.TextureDefinition("side_tex", TEXTURE_PATH, "base", "grass_side")))
                .textureVariables(List.of("all"))
                .textureVariable("all", "#side_tex")
                .elements(List.of(element(face("#all"))))
                .build();

        assertEquals("runtime_source", source.modelSource);
        assertEquals(1, source.textures.size());
        assertTrue(source.textureVariables.contains("all"));
        assertEquals("#side_tex", source.resolvedTextureVariables.get("all"));
        assertEquals("grass_side", source.getFaceTexture(source.elements.getFirst().faces().get("north")).texture());
        assertThrows(UnsupportedOperationException.class, () -> source.textures.put("x",
                new BlockModel.TextureDefinition("x", TEXTURE_PATH, "base", "grass_side")));
    }

    @Test
    void buildsVariantsIndependently() {
        BlockModel model = BlockModel.builder(ID)
                .variant("empty_variant", BlockModel.builder(ID))
                .variant("textured_variant", BlockModel.builder(ID)
                        .texture("side_tex", TEXTURE_PATH, "base", "grass_side")
                        .textureVariable("all", "#side_tex")
                        .element(element(face("#all"))))
                .build();

        BlockModel empty = model.getVariant("empty_variant");
        assertNotNull(empty);
        assertEquals(ID, empty.identifier);
        assertEquals("empty_variant", empty.variantName);
        assertTrue(empty.textures.isEmpty());
        assertTrue(empty.elements.isEmpty());
        assertTrue(empty.variants.isEmpty());

        BlockModel textured = model.getVariant("textured_variant");
        assertNotNull(textured);
        assertEquals(ID, textured.identifier);
        assertEquals("textured_variant", textured.variantName);
        assertEquals(1, textured.textures.size());
        assertEquals("grass_side", textured.getFaceTexture(textured.elements.getFirst().faces().get("north")).texture());
        assertTrue(model.elements.isEmpty());
    }

    @Test
    void providesEmptyModelsThroughOf() {
        Identifier air = Identifier.withDefaultNamespace("air");
        BlockModel empty = BlockModel.of(air);
        BlockModel builderEmpty = BlockModelBuilder.of(air);

        for (BlockModel model : List.of(empty, builderEmpty)) {
            assertEquals(air, model.identifier);
            assertEquals("custom", model.modelSource);
            assertTrue(model.textures.isEmpty());
            assertTrue(model.textureVariables.isEmpty());
            assertTrue(model.resolvedTextureVariables.isEmpty());
            assertTrue(model.elements.isEmpty());
            assertTrue(model.variants.isEmpty());
            assertNull(model.variantName);
        }
        assertThrows(NullPointerException.class, () -> BlockModel.of(null));
        assertThrows(NullPointerException.class, () -> BlockModelBuilder.of(null));
    }

    @Test
    void rejectsInvalidAssembledData() {
        assertThrows(NullPointerException.class, () -> BlockModel.builder(null));
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).modelSource(" "));
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).textureVariable("top", "top_tex").build());
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).textureVariable("top", "#missing").build());
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).textureVariable(" "));
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).element(element(face("#missing"))).build());
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).elements(List.of(element(face("#missing")))).build());

        Identifier other = Identifier.withDefaultNamespace("other_model");
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).variant("bad", BlockModel.builder(other)));
        BlockModelBuilder nested = BlockModel.builder(ID).variant("inner", BlockModel.builder(ID));
        assertThrows(IllegalArgumentException.class, () -> BlockModel.builder(ID).variant("outer", nested).build());
    }

    @Test
    void builtModelsAreImmutableSnapshotsAndSerializable() throws Exception {
        BlockModelBuilder builder = BlockModel.builder(ID)
                .texture("side_tex", TEXTURE_PATH, "base", "grass_side")
                .textureVariable("all", "#side_tex")
                .element(element(face("#all")));
        BlockModel model = builder.build();
        int originalElements = model.elements.size();
        builder.element(element(face("#all"))).textureVariable("extra");

        assertEquals(originalElements, model.elements.size());
        assertFalse(model.textureVariables.contains("extra"));
        assertTrue(model.textures.containsKey("side_tex"));

        var bytes = new java.io.ByteArrayOutputStream();
        try (var out = new java.io.ObjectOutputStream(bytes)) {
            out.writeObject(model);
        }
        BlockModel restored;
        try (var in = new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (BlockModel) in.readObject();
        }
        assertEquals(model.identifier, restored.identifier);
        assertEquals(model.textures, restored.textures);
        assertEquals(model.resolvedTextureVariables, restored.resolvedTextureVariables);
        assertEquals(model.elements, restored.elements);
    }
}
