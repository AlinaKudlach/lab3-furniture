package com.lab3;

import com.lab3.repository.ListRepository;
import com.lab3.repository.MapRepository;
import com.lab3.ui.MenuManager;

public class Main {
    public static void main(String[] args) {

        ListRepository listRepo = new ListRepository();
        MapRepository mapRepo = new MapRepository();

        MenuManager menu = new MenuManager();
        menu.start(listRepo, mapRepo);
    }
}