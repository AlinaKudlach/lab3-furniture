package com.lab3;

import com.lab3.gui.FurnitureTableModel;
import com.lab3.model.FurnitureSet;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FurnitureTableModelTest {

    @Test
    public void testEmptyModel() {
        FurnitureTableModel model = new FurnitureTableModel();
        assertEquals(0, model.getRowCount());
        assertEquals(6, model.getColumnCount());
    }

    @Test
    public void testColumnNames() {
        FurnitureTableModel model = new FurnitureTableModel();
        assertEquals("ID", model.getColumnName(0));
        assertEquals("Название", model.getColumnName(1));
        assertEquals("Тип", model.getColumnName(2));
        assertEquals("Материал", model.getColumnName(3));
        assertEquals("Цена", model.getColumnName(4));
        assertEquals("Дата", model.getColumnName(5));
    }

    @Test
    public void testSetData() {
        FurnitureTableModel model = new FurnitureTableModel();
        List<FurnitureSet> data = Arrays.asList(
                new FurnitureSet(1, "Кухня", "Кухня", "ДСП", 15000.0, new Date()),
                new FurnitureSet(2, "Спальня", "Спальня", "Дерево", 45000.0, new Date())
        );
        model.setData(data);
        assertEquals(2, model.getRowCount());
    }

    @Test
    public void testGetValueAt() {
        FurnitureTableModel model = new FurnitureTableModel();
        FurnitureSet fs = new FurnitureSet(1, "Кухня", "Кухня", "ДСП", 15000.0, new Date());
        model.setData(Arrays.asList(fs));

        assertEquals(1, model.getValueAt(0, 0));
        assertEquals("Кухня", model.getValueAt(0, 1));
        assertEquals("Кухня", model.getValueAt(0, 2));
        assertEquals("ДСП", model.getValueAt(0, 3));
        assertEquals(15000.0, model.getValueAt(0, 4));
    }

    @Test
    public void testGetAt() {
        FurnitureTableModel model = new FurnitureTableModel();
        FurnitureSet fs = new FurnitureSet(1, "Кухня", "Кухня", "ДСП", 15000.0, new Date());
        model.setData(Arrays.asList(fs));
        assertSame(fs, model.getAt(0));
    }
}