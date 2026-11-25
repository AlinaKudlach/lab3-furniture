package com.lab3.builder;

import com.lab3.model.FurnitureSet;

public abstract class FurnitureSetBuilder {
    protected FurnitureSet product = new FurnitureSet();

    public abstract void buildName();
    public abstract void buildType();
    public abstract void buildMaterial();
    public abstract void buildPrice();
    public abstract void buildDate();

    public FurnitureSet getResult() {
        return product;
    }
}