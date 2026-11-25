package com.lab3.builder;

import com.lab3.model.FurnitureSet;

public class FactoryDirector {
    public FurnitureSet build(FurnitureSetBuilder builder) {
        builder.buildName();
        builder.buildType();
        builder.buildMaterial();
        builder.buildPrice();
        builder.buildDate();
        return builder.getResult();
    }
}