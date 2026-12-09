package com.lab3.gui;

import com.lab3.model.FurnitureSet;

import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class FurnitureTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Название", "Тип", "Материал", "Цена", "Дата"};
    private List<FurnitureSet> data = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

    public void setData(List<FurnitureSet> data) {
        this.data = new ArrayList<>(data);
        fireTableDataChanged();
    }

    public FurnitureSet getAt(int row) {
        return data.get(row);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        FurnitureSet fs = data.get(rowIndex);
        switch (columnIndex) {
            case 0: return fs.getId();
            case 1: return fs.getName();
            case 2: return fs.getType();
            case 3: return fs.getMaterial();
            case 4: return fs.getPrice();
            case 5: return sdf.format(fs.getReleaseDate());
            default: return "";
        }
    }
}