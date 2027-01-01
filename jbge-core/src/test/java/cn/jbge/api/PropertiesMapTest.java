package cn.jbge.api;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertiesMapTest {

    @Test
    void storesPropertiesAndPreservesInsertionOrder() {
        PropertiesMap properties = new PropertiesMap(Identifier.withDefaultNamespace("test_properties"));
        Identifier first = Identifier.withDefaultNamespace("first");
        Identifier second = Identifier.withDefaultNamespace("second");
        Identifier third = Identifier.withDefaultNamespace("third");

        assertNull(properties.put(first, 1));
        assertNull(properties.put(second, true));
        assertNull(properties.put(third, "text"));
        properties.put(Identifier.withDefaultNamespace("fourth"), Properties.floating(1.5F));

        assertEquals(4, properties.size());
        assertEquals(1, properties.get(first).getAsInt());
        assertTrue(properties.get(second).getAsBool());
        assertEquals("text", properties.get(third).getAsString());
        assertEquals(1.5F, properties.get(Identifier.withDefaultNamespace("fourth")).getAsFloat());
        assertEquals(
                List.of(first, second, third, Identifier.withDefaultNamespace("fourth")),
                new ArrayList<>(properties.keySet())
        );

        Map<Identifier, Properties> extra = new LinkedHashMap<>();
        extra.put(Identifier.withDefaultNamespace("fifth"), Properties.integer(5));
        properties.putAll(extra);
        assertEquals(5, properties.size());
        assertEquals(5, properties.get(Identifier.withDefaultNamespace("fifth")).getAsInt());

        assertTrue(properties.containsKey(first));
        assertEquals(1, properties.remove(first).getAsInt());
        assertNull(properties.get(first));
        properties.clear();
        assertTrue(properties.isEmpty());
    }

    @Test
    void rejectsNullKeysAndValues() {
        PropertiesMap properties = new PropertiesMap(Identifier.withDefaultNamespace("null_test"));
        Identifier key = Identifier.withDefaultNamespace("key");
        properties.put(key, 1);

        assertThrows(NullPointerException.class, () -> new PropertiesMap(null));
        assertThrows(NullPointerException.class, () -> properties.put(null, 1));
        assertThrows(NullPointerException.class, () -> properties.put(key, (Properties) null));
        assertThrows(NullPointerException.class, () -> properties.put(key, (String) null));
        assertThrows(NullPointerException.class, () -> properties.get(null));
        assertThrows(NullPointerException.class, () -> properties.containsKey(null));
        assertThrows(NullPointerException.class, () -> properties.remove(null));
        assertThrows(NullPointerException.class, () -> properties.containsValue(null));
        assertThrows(NullPointerException.class, () -> properties.putAll(null));
    }

    @Test
    void entrySetCanReplaceButNotNullValues() {
        PropertiesMap properties = new PropertiesMap(Identifier.withDefaultNamespace("entry_test"));
        Identifier key = Identifier.withDefaultNamespace("key");
        properties.put(key, 1);

        Map.Entry<Identifier, Properties> entry = properties.entrySet().iterator().next();
        assertEquals(key, entry.getKey());
        assertEquals(1, entry.getValue().getAsInt());

        entry.setValue(Properties.integer(2));
        assertEquals(2, properties.get(key).getAsInt());
        assertThrows(NullPointerException.class, () -> entry.setValue(null));

        properties.entrySet().clear();
        assertTrue(properties.isEmpty());
    }

    @Test
    void serializesAndRestoresAllProperties() throws Exception {
        PropertiesMap properties = new PropertiesMap(Identifier.withDefaultNamespace("serialized_properties"));
        Identifier key = Identifier.withDefaultNamespace("key");
        properties.put(key, 42);
        properties.put(Identifier.withDefaultNamespace("flag"), true);
        properties.put(Identifier.withDefaultNamespace("name"), "value");
        properties.put(Identifier.withDefaultNamespace("ratio"), 0.5F);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(properties);
        }

        PropertiesMap restored;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (PropertiesMap) in.readObject();
        }

        assertEquals(properties.getIdentifier(), restored.getIdentifier());
        assertEquals(4, restored.size());
        assertEquals(42, restored.get(key).getAsInt());
        assertEquals(true, restored.get(Identifier.withDefaultNamespace("flag")).getAsBool());
        assertEquals("value", restored.get(Identifier.withDefaultNamespace("name")).getAsString());
        assertEquals(0.5F, restored.get(Identifier.withDefaultNamespace("ratio")).getAsFloat());
    }

}
