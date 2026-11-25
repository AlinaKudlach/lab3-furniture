package com.lab3.builder;

import java.util.Date;

public class BedroomBuilder extends FurnitureSetBuilder {
    private String name;
    private String material;
    private double price;

    public BedroomBuilder(String name, String material, double price) {
        this.name = name;
        this.material = material;
        this.price = price;
    }

    @Override public void buildName() { product.setName(name); }
    @Override public void buildType() { product.setType("Спальня"); }
    @Override public void buildMaterial() { product.setMaterial(material); }
    @Override public void buildPrice() { product.setPrice(price); }
    @Override public void buildDate() { product.setReleaseDate(new Date()); }
}