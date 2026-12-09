package com.lab3;

import com.lab3.gui.FileType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FileTypeTest {

    @Test
    public void testLabels() {
        assertEquals("TXT", FileType.TXT.getLabel());
        assertEquals("XML (DOM)", FileType.XML_DOM.getLabel());
        assertEquals("XML (SAX)", FileType.XML_SAX.getLabel());
        assertEquals("XML (StAX)", FileType.XML_STAX.getLabel());
        assertEquals("JSON", FileType.JSON.getLabel());
    }

    @Test
    public void testToString() {
        assertEquals("TXT", FileType.TXT.toString());
        assertEquals("JSON", FileType.JSON.toString());
    }

    @Test
    public void testValues() {
        assertEquals(5, FileType.values().length);
    }
}