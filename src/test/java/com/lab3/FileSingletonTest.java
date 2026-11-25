package com.lab3;

import com.lab3.singleton.FileSingleton;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FileSingletonTest {

    @Test
    public void testSingletonSameInstance() {
        FileSingleton instance1 = FileSingleton.getInstance();
        FileSingleton instance2 = FileSingleton.getInstance();
        assertSame(instance1, instance2);
    }

    @Test
    public void testSingletonNotNull() {
        FileSingleton instance = FileSingleton.getInstance();
        assertNotNull(instance);
    }

    @Test
    public void testMaterialsNotEmpty() {
        FileSingleton instance = FileSingleton.getInstance();
        assertFalse(instance.getMaterials().isEmpty());
    }

    @Test
    public void testTypesNotEmpty() {
        FileSingleton instance = FileSingleton.getInstance();
        assertFalse(instance.getTypes().isEmpty());
    }
}