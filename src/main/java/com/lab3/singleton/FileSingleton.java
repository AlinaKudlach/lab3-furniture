package com.lab3.singleton;

import com.lab3.model.FurnitureSet;
import com.lab3.service.FileHandler;

import java.util.*;

public class FileSingleton {
    private static FileSingleton instance;
    private final String filename = "furniture.txt";
    private List<FurnitureSet> cache;
    private Set<String> materials;
    private Set<String> types;

    private FileSingleton() {
        cache = FileHandler.readFromFile(filename);
        materials = new LinkedHashSet<>(Arrays.asList("ДСП", "МДФ", "Дерево", "Стекло", "Металл"));
        types = new LinkedHashSet<>(Arrays.asList("Кухня", "Спальня", "Гостиная", "Прихожая", "Детская"));
    }

    public static FileSingleton getInstance() {
        if (instance == null) {
            instance = new FileSingleton();
        }
        return instance;
    }

    public List<FurnitureSet> getAll() {
        return cache;
    }

    public void save() {
        FileHandler.writeToFile(filename, cache);
    }

    public void add(FurnitureSet item) {
        cache.add(item);
    }

    public void delete(int id) {
        cache.removeIf(item -> item.getId() == id);
    }

    public Set<String> getMaterials() {
        return materials;
    }

    public Set<String> getTypes() {
        return types;
    }
}