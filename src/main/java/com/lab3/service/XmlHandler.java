package com.lab3.service;

import com.lab3.model.FurnitureSet;

// Импорты для DOM
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

// Импорты для SAX
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

// Импорты для StAX
import javax.xml.stream.*;
import javax.xml.stream.events.*;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class XmlHandler {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd-MM-yyyy");

    public static void writeToXmlDOM(String filename, List<FurnitureSet> items) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();
            Element root = doc.createElement("furniture");
            doc.appendChild(root);

            for (FurnitureSet item : items) {
                Element fs = doc.createElement("furnitureSet");
                fs.setAttribute("id", String.valueOf(item.getId()));
                fs.appendChild(createEl(doc, "name", item.getName()));
                fs.appendChild(createEl(doc, "type", item.getType()));
                fs.appendChild(createEl(doc, "material", item.getMaterial()));
                fs.appendChild(createEl(doc, "price", String.valueOf(item.getPrice())));
                fs.appendChild(createEl(doc, "releaseDate", SDF.format(item.getReleaseDate())));
                root.appendChild(fs);
            }

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(filename)));
            System.out.println("XML записан (DOM): " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка DOM: " + e.getMessage());
        }
    }

    public static List<FurnitureSet> readFromXmlDOM(String filename) {
        List<FurnitureSet> result = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(filename));
            NodeList nodeList = doc.getElementsByTagName("furnitureSet");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element el = (Element) nodeList.item(i);
                int id = Integer.parseInt(el.getAttribute("id"));
                String name = el.getElementsByTagName("name").item(0).getTextContent();
                String type = el.getElementsByTagName("type").item(0).getTextContent();
                String material = el.getElementsByTagName("material").item(0).getTextContent();
                double price = Double.parseDouble(el.getElementsByTagName("price").item(0).getTextContent());
                Date date = SDF.parse(el.getElementsByTagName("releaseDate").item(0).getTextContent());
                result.add(new FurnitureSet(id, name, type, material, price, date));
            }
            System.out.println("XML прочитан (DOM): " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка DOM: " + e.getMessage());
        }
        return result;
    }

    private static Element createEl(Document doc, String name, String value) {
        Element el = doc.createElement(name);
        el.setTextContent(value);
        return el;
    }

    public static List<FurnitureSet> readFromXmlSAX(String filename) {
        List<FurnitureSet> result = new ArrayList<>();
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();

            DefaultHandler handler = new DefaultHandler() {
                StringBuilder text = new StringBuilder();
                int id = 0;
                String name, type, material;
                double price;
                Date date;
                String currentTag = "";

                @Override
                public void startElement(String uri, String localName, String qName, Attributes attributes) {
                    currentTag = qName;
                    text.setLength(0);
                    if ("furnitureSet".equals(qName)) {
                        id = Integer.parseInt(attributes.getValue("id"));
                    }
                }

                @Override
                public void characters(char[] ch, int start, int length) {
                    text.append(ch, start, length);
                }

                @Override
                public void endElement(String uri, String localName, String qName) {
                    String val = text.toString().trim();
                    switch (qName) {
                        case "name": name = val; break;
                        case "type": type = val; break;
                        case "material": material = val; break;
                        case "price": price = Double.parseDouble(val); break;
                        case "releaseDate":
                            try { date = SDF.parse(val); } catch (Exception ignored) {}
                            break;
                        case "furnitureSet":
                            result.add(new FurnitureSet(id, name, type, material, price, date));
                            break;
                    }
                }
            };

            parser.parse(new File(filename), handler);
            System.out.println("XML прочитан (SAX): " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка SAX: " + e.getMessage());
        }
        return result;
    }

    public static void writeToXmlStAX(String filename, List<FurnitureSet> items) {
        try {
            XMLOutputFactory factory = XMLOutputFactory.newInstance();
            XMLStreamWriter writer = factory.createXMLStreamWriter(new FileWriter(filename));

            writer.writeStartDocument("UTF-8", "1.0");
            writer.writeCharacters("\n");
            writer.writeStartElement("furniture");
            writer.writeCharacters("\n");

            for (FurnitureSet item : items) {
                writer.writeCharacters("    ");
                writer.writeStartElement("furnitureSet");
                writer.writeAttribute("id", String.valueOf(item.getId()));
                writer.writeCharacters("\n");

                writeTag(writer, "name", item.getName());
                writeTag(writer, "type", item.getType());
                writeTag(writer, "material", item.getMaterial());
                writeTag(writer, "price", String.valueOf(item.getPrice()));
                writeTag(writer, "releaseDate", SDF.format(item.getReleaseDate()));

                writer.writeCharacters("    ");
                writer.writeEndElement();
                writer.writeCharacters("\n");
            }

            writer.writeEndElement();
            writer.writeEndDocument();
            writer.close();
            System.out.println("XML записан (StAX): " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка StAX: " + e.getMessage());
        }
    }

    private static void writeTag(XMLStreamWriter writer, String tag, String value) throws XMLStreamException {
        writer.writeCharacters("        ");
        writer.writeStartElement(tag);
        writer.writeCharacters(value);
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }

    public static List<FurnitureSet> readFromXmlStAX(String filename) {
        List<FurnitureSet> result = new ArrayList<>();
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLStreamReader reader = factory.createXMLStreamReader(new FileReader(filename));

            int id = 0;
            String name = "", type = "", material = "";
            double price = 0;
            Date date = null;
            String currentTag = "";

            while (reader.hasNext()) {
                int event = reader.next();

                if (event == XMLStreamConstants.START_ELEMENT) {
                    currentTag = reader.getLocalName();
                    if ("furnitureSet".equals(currentTag)) {
                        id = Integer.parseInt(reader.getAttributeValue(null, "id"));
                    }
                } else if (event == XMLStreamConstants.CHARACTERS) {
                    String val = reader.getText().trim();
                    if (val.isEmpty()) continue;
                    switch (currentTag) {
                        case "name": name = val; break;
                        case "type": type = val; break;
                        case "material": material = val; break;
                        case "price": price = Double.parseDouble(val); break;
                        case "releaseDate":
                            try { date = SDF.parse(val); } catch (Exception ignored) {}
                            break;
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    if ("furnitureSet".equals(reader.getLocalName())) {
                        result.add(new FurnitureSet(id, name, type, material, price, date));
                    }
                }
            }
            reader.close();
            System.out.println("XML прочитан (StAX): " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка StAX: " + e.getMessage());
        }
        return result;
    }
}