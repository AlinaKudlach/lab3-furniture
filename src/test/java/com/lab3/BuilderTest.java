package com.lab3;

import com.lab3.builder.*;
import com.lab3.model.FurnitureSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BuilderTest {

    @Test
    public void testKitchenBuilder() {
        FurnitureSetBuilder builder = new KitchenBuilder("Тест Кухня", "МДФ", 20000.0);
        FactoryDirector director = new FactoryDirector();
        FurnitureSet result = director.build(builder);

        assertEquals("Тест Кухня", result.getName());
        assertEquals("Кухня", result.getType());
        assertEquals("МДФ", result.getMaterial());
        assertEquals(20000.0, result.getPrice());
        assertNotNull(result.getReleaseDate());
    }

    @Test
    public void testBedroomBuilder() {
        FurnitureSetBuilder builder = new BedroomBuilder("Тест Спальня", "Дерево", 50000.0);
        FactoryDirector director = new FactoryDirector();
        FurnitureSet result = director.build(builder);

        assertEquals("Тест Спальня", result.getName());
        assertEquals("Спальня", result.getType());
        assertEquals("Дерево", result.getMaterial());
        assertEquals(50000.0, result.getPrice());
    }

    @Test
    public void testLivingRoomBuilder() {
        FurnitureSetBuilder builder = new LivingRoomBuilder("Тест Гостиная", "МДФ", 32000.0);
        FactoryDirector director = new FactoryDirector();
        FurnitureSet result = director.build(builder);

        assertEquals("Тест Гостиная", result.getName());
        assertEquals("Гостиная", result.getType());
        assertEquals(32000.0, result.getPrice());
    }

    @Test
    public void testBuilderCreatesDifferentProducts() {
        FurnitureSetBuilder builder1 = new KitchenBuilder("Кухня 1", "ДСП", 15000.0);
        FurnitureSetBuilder builder2 = new KitchenBuilder("Кухня 2", "МДФ", 25000.0);
        FactoryDirector director = new FactoryDirector();

        FurnitureSet result1 = director.build(builder1);
        FurnitureSet result2 = director.build(builder2);

        assertNotEquals(result1.getName(), result2.getName());
        assertNotEquals(result1.getPrice(), result2.getPrice());
    }
}