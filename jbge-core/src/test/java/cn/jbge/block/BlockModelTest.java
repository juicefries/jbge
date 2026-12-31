package cn.jbge.block;

import cn.jbge.api.Identifier;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BlockModelTest {

    @Test
    public void loadsBaseBlockModel() {
        BlockModel grass = BlockModel.loadFromFile(Identifier.withDefaultNamespace("grass"));
        Assertions.assertEquals(1, grass.elements.size());
        Assertions.assertEquals("grass_top", grass.getFaceTexture(grass.elements.getFirst().faces().get("up")).texture());
        Assertions.assertTrue(grass.variants.isEmpty());
        Assertions.assertNull(grass.variantName);
    }

    @Test
    public void resolvesIndependentVariantModels() {
        Identifier id = Identifier.withDefaultNamespace("variant_test");
        BlockModel model = BlockModel.loadFromFile(id);
        Assertions.assertEquals(1, model.elements.size());
        Assertions.assertEquals(4, model.variants.size());
        Assertions.assertTrue(model.hasVariant("empty_object"));
        Assertions.assertNull(model.getVariant("missing"));

        BlockModel empty = model.getVariant("empty_object");
        Assertions.assertNotNull(empty);
        Assertions.assertEquals("empty_object", empty.variantName);
        Assertions.assertEquals(id, empty.identifier);
        Assertions.assertTrue(empty.elements.isEmpty());
        Assertions.assertTrue(empty.textures.isEmpty());

        BlockModel reference = model.getVariant("model_reference");
        Assertions.assertNotNull(reference);
        Assertions.assertEquals("jbge:block/grass", reference.modelSource);
        Assertions.assertEquals(1, reference.elements.size());
        Assertions.assertEquals("grass_top", reference.getFaceTexture(reference.elements.getFirst().faces().get("up")).texture());
        Assertions.assertEquals("grass_side", reference.getFaceTexture(reference.elements.getFirst().faces().get("north")).texture());
        Assertions.assertTrue(reference.variants.isEmpty());

        BlockModel override = model.getVariant("elements_override");
        Assertions.assertNotNull(override);
        Assertions.assertTrue(override.elements.isEmpty());
        Assertions.assertEquals("grass_top", override.getTextureForVariable("top").texture());

        BlockModel selfReference = model.getVariant("self_reference");
        Assertions.assertNotNull(selfReference);
        Assertions.assertEquals("jbge:block/variant_test", selfReference.modelSource);
        Assertions.assertEquals(1, selfReference.elements.size());
        Assertions.assertEquals("grass_top", selfReference.getFaceTexture(selfReference.elements.getFirst().faces().get("up")).texture());
    }

    @Test
    public void serializesBlockModelWithVariants() throws Exception {
        BlockModel model = BlockModel.loadFromFile(Identifier.withDefaultNamespace("variant_test"));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(model);
        }
        BlockModel copy;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            copy = Assertions.assertInstanceOf(BlockModel.class, in.readObject());
        }
        Assertions.assertEquals(model.identifier, copy.identifier);
        Assertions.assertEquals(model.modelSource, copy.modelSource);
        Assertions.assertEquals(model.variantName, copy.variantName);
        Assertions.assertEquals(model.textures, copy.textures);
        Assertions.assertEquals(model.textureVariables, copy.textureVariables);
        Assertions.assertEquals(model.resolvedTextureVariables, copy.resolvedTextureVariables);
        Assertions.assertEquals(model.elements, copy.elements);
        Assertions.assertEquals(model.variants.keySet(), copy.variants.keySet());
        BlockModel reference = copy.getVariant("model_reference");
        Assertions.assertNotNull(reference);
        Assertions.assertEquals("grass_side", reference.getFaceTexture(reference.elements.getFirst().faces().get("north")).texture());
        Assertions.assertNull(copy.getVariant("missing"));
    }
}
