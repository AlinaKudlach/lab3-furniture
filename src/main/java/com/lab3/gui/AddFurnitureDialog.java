package com.lab3.gui;

import com.lab3.builder.*;
import com.lab3.model.FurnitureSet;
import com.lab3.singleton.FileSingleton;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddFurnitureDialog extends JDialog {

    private JTextField idField = new JTextField(10);
    private JTextField nameField = new JTextField(20);
    private JComboBox<String> typeBox;
    private JComboBox<String> materialBox;
    private JTextField priceField = new JTextField(10);
    private JTextField dateField = new JTextField(10);
    private JButton okButton = new JButton("Создать");
    private JButton cancelButton = new JButton("Отмена");

    private FurnitureSet result = null;

    public AddFurnitureDialog(Frame owner, FileSingleton db) {
        super(owner, "Добавить гарнитур", true);

        typeBox = new JComboBox<>(db.getTypes().toArray(new String[0]));
        materialBox = new JComboBox<>(db.getMaterials().toArray(new String[0]));
        dateField.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date()));

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        addRow(gbc, row++, "ID:", idField);
        addRow(gbc, row++, "Название:", nameField);
        addRow(gbc, row++, "Тип:", typeBox);
        addRow(gbc, row++, "Материал:", materialBox);
        addRow(gbc, row++, "Цена:", priceField);
        addRow(gbc, row++, "Дата (дд-мм-гггг):", dateField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(okButton);
        buttons.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        add(buttons, gbc);

        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 1;
        add(field, gbc);
    }

    private void onOk() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            String material = (String) materialBox.getSelectedItem();
            double price = Double.parseDouble(priceField.getText().trim());
            Date date = new SimpleDateFormat("dd-MM-yyyy").parse(dateField.getText().trim());

            FurnitureSetBuilder builder;
            switch (type) {
                case "Кухня": builder = new KitchenBuilder(name, material, price); break;
                case "Спальня": builder = new BedroomBuilder(name, material, price); break;
                case "Гостиная": builder = new LivingRoomBuilder(name, material, price); break;
                default: builder = new KitchenBuilder(name, material, price); break;
            }
            FactoryDirector director = new FactoryDirector();
            FurnitureSet fs = director.build(builder);
            fs.setId(id);
            result = fs;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка ввода: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public FurnitureSet getResult() {
        return result;
    }
}