package com.lab3.gui;

public enum FileType {
    TXT("TXT"),
    XML_DOM("XML (DOM)"),
    XML_SAX("XML (SAX)"),
    XML_STAX("XML (StAX)"),
    JSON("JSON");

    private final String label;

    FileType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}