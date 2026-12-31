package cn.jbge.api;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Iterator;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistryKeyTest {

    @Test
    void registryKeyGraphRoundTrips() throws Exception {
        RegistryKey<Object> root = RegistryKey.build(Identifier.withDefaultNamespace("root"), null);
        RegistryKey<Object> child = RegistryKey.build(Identifier.withDefaultNamespace("child"), root);
        child.register(Identifier.withDefaultNamespace("entry"), "value");
        root.register(Identifier.withDefaultNamespace("child"), child);
        child.lockout();

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(child);
        }

        RegistryKey<?> restored;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (RegistryKey<?>) in.readObject();
        }

        assertNotSame(child, restored);
        assertEquals(child.getIdentifier(), restored.getIdentifier());
        assertEquals("value", restored.get(Identifier.withDefaultNamespace("entry")));
        assertTrue(restored.isLockout());
        assertNotNull(restored.getParent());
        assertEquals(root.getIdentifier(), restored.getParent().getIdentifier());
        assertSame(restored, restored.getParent().get(Identifier.withDefaultNamespace("child")));
    }

    @Test
    void lockoutRejectsRegistrationAndIsIdempotent() {
        RegistryKey<String> key = RegistryKey.build(Identifier.withDefaultNamespace("test_lockout"), null);
        Identifier first = Identifier.withDefaultNamespace("first");
        Identifier second = Identifier.withDefaultNamespace("second");
        key.register(first, "value");

        assertTrue(key.isNonEmpty());
        assertFalse(key.isEmpty());
        assertTrue(key.contains(first));
        assertFalse(key.contains(second));
        assertFalse(key.contains((Identifier) null));
        assertEquals("value", key.get(first));
        assertEquals("value", key.getOrDefault(first, "fallback"));
        assertEquals("fallback", key.getOrDefault(second, "fallback"));
        assertThrows(IllegalStateException.class, () -> key.register(first, "duplicate"));
        assertThrows(NullPointerException.class, () -> key.get((Identifier) null));
        assertThrows(NullPointerException.class, () -> key.register(null, "value"));
        assertThrows(NullPointerException.class, () -> key.register(first, null));

        key.lockout();
        key.lockout();
        assertTrue(key.isLockout());
        assertThrows(IllegalStateException.class, () -> key.register(second, "value"));
    }

    @Test
    void entrySetEntriesAreReadOnly() {
        RegistryKey<String> key = RegistryKey.build(Identifier.withDefaultNamespace("test_entry_set"), null);
        key.register(Identifier.withDefaultNamespace("entry"), "value");

        Iterator<Map.Entry<Identifier, String>> iterator = key.entrySet().iterator();
        Map.Entry<Identifier, String> entry = iterator.next();
        assertEquals("value", entry.getValue());
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("changed"));
        assertThrows(UnsupportedOperationException.class, () -> key.entrySet().clear());
    }
}
