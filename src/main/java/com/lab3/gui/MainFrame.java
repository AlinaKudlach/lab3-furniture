package com.lab3.gui;

import com.lab3.model.FurnitureSet;
import com.lab3.repository.ListRepository;
import com.lab3.repository.MapRepository;
import com.lab3.service.*;
import com.lab3.singleton.FileSingleton;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final ListRepository listRepo = new ListRepository();
    private final MapRepository mapRepo = new MapRepository();
    private final FileSingleton db = FileSingleton.getInstance();
    private final FurnitureTableModel tableModel = new FurnitureTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel status = new JLabel("Готово");

    public MainFrame() {
        super("Фабрика мебельных гарнитуров — Lab 5");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addBtn = new JButton("Добавить");
        JButton delBtn = new JButton("Удалить");
        JButton saveBtn = new JButton("Сохранить");
        JButton loadBtn = new JButton("Загрузить");
        JButton encryptBtn = new JButton("Шифрование");
        JButton archiveBtn = new JButton("Архивация");
        JButton sortPriceBtn = new JButton("Сорт. по цене");
        JButton sortDateBtn = new JButton("Сорт. по дате");

        top.add(addBtn);
        top.add(delBtn);
        top.add(saveBtn);
        top.add(loadBtn);
        top.add(encryptBtn);
        top.add(archiveBtn);
        top.add(sortPriceBtn);
        top.add(sortDateBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        delBtn.addActionListener(e -> onDelete());
        saveBtn.addActionListener(e -> onSave());
        loadBtn.addActionListener(e -> onLoad());
        encryptBtn.addActionListener(e -> onEncryption());
        archiveBtn.addActionListener(e -> onArchive());
        sortPriceBtn.addActionListener(e -> onSortPrice());
        sortDateBtn.addActionListener(e -> onSortDate());

        loadInitialData();
    }

    private void loadInitialData() {
        List<FurnitureSet> loaded = db.getAll();
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        tableModel.setData(listRepo.getAll());
    }

    private void onAdd() {
        AddFurnitureDialog dialog = new AddFurnitureDialog(this, db);
        dialog.setVisible(true);
        FurnitureSet fs = dialog.getResult();
        if (fs != null) {
            listRepo.add(fs);
            mapRepo.add(fs);
            tableModel.setData(listRepo.getAll());
            status.setText("Добавлено: " + fs.getName());
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите строку", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FurnitureSet fs = tableModel.getAt(row);
        listRepo.delete(fs.getId());
        mapRepo.delete(fs.getId());
        tableModel.setData(listRepo.getAll());
        status.setText("Удалено ID=" + fs.getId());
    }

    private void onSave() {
        FileType type = chooseFileType("Сохранить как...");
        if (type == null) {
            status.setText("Сохранение отменено");
            return;
        }

        switch (type) {
            case TXT:
                new TaskWorker(() -> {
                    db.getAll().clear();
                    db.getAll().addAll(listRepo.getAll());
                    db.save();
                }, status, "Сохранено в TXT").execute();
                break;
            case XML_DOM:
                new TaskWorker(() -> XmlHandler.writeToXmlDOM("furniture.xml", listRepo.getAll()),
                        status, "XML (DOM) сохранён").execute();
                break;
            case XML_STAX:
                new TaskWorker(() -> XmlHandler.writeToXmlStAX("furniture.xml", listRepo.getAll()),
                        status, "XML (StAX) сохранён").execute();
                break;
            case JSON:
                new TaskWorker(() -> JsonHandler.writeToJson("furniture.json", listRepo.getAll()),
                        status, "JSON сохранён").execute();
                break;
            case XML_SAX:
                JOptionPane.showMessageDialog(this, "SAX не поддерживает запись", "Ошибка", JOptionPane.WARNING_MESSAGE);
                break;
        }
    }

    private void onLoad() {
        FileType type = chooseFileType("Загрузить из...");
        if (type == null) {
            status.setText("Загрузка отменена");
            return;
        }

        switch (type) {
            case TXT:
                new TaskWorker(() -> {
                    List<FurnitureSet> loaded = db.getAll();
                    listRepo.getAll().clear();
                    mapRepo.getAll().clear();
                    for (FurnitureSet fs : loaded) { listRepo.add(fs); mapRepo.add(fs); }
                }, status, "Загружено из TXT").execute();
                break;
            case XML_DOM:
                new TaskWorker(() -> {
                    List<FurnitureSet> loaded = XmlHandler.readFromXmlDOM("furniture.xml");
                    listRepo.getAll().clear(); mapRepo.getAll().clear();
                    for (FurnitureSet fs : loaded) { listRepo.add(fs); mapRepo.add(fs); }
                }, status, "XML (DOM) загружен").execute();
                break;
            case XML_SAX:
                new TaskWorker(() -> {
                    List<FurnitureSet> loaded = XmlHandler.readFromXmlSAX("furniture.xml");
                    listRepo.getAll().clear(); mapRepo.getAll().clear();
                    for (FurnitureSet fs : loaded) { listRepo.add(fs); mapRepo.add(fs); }
                }, status, "XML (SAX) загружен").execute();
                break;
            case XML_STAX:
                new TaskWorker(() -> {
                    List<FurnitureSet> loaded = XmlHandler.readFromXmlStAX("furniture.xml");
                    listRepo.getAll().clear(); mapRepo.getAll().clear();
                    for (FurnitureSet fs : loaded) { listRepo.add(fs); mapRepo.add(fs); }
                }, status, "XML (StAX) загружен").execute();
                break;
            case JSON:
                new TaskWorker(() -> {
                    List<FurnitureSet> loaded = JsonHandler.readFromJson("furniture.json");
                    listRepo.getAll().clear(); mapRepo.getAll().clear();
                    for (FurnitureSet fs : loaded) { listRepo.add(fs); mapRepo.add(fs); }
                }, status, "JSON загружен").execute();
                break;
        }

        SwingUtilities.invokeLater(() -> tableModel.setData(listRepo.getAll()));
    }

    private FileType chooseFileType(String title) {
        FileType[] options = {FileType.TXT, FileType.XML_DOM, FileType.XML_SAX, FileType.XML_STAX, FileType.JSON};
        FileType result = (FileType) JOptionPane.showInputDialog(
                this, "Выберите тип файла:", title,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        return result;
    }

    private void onEncryption() {
        String[] options = {"Зашифровать", "Расшифровать"};
        int choice = JOptionPane.showOptionDialog(this,
                "Выберите действие", "Шифрование",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            String key = JOptionPane.showInputDialog(this, "Введите ключ (16 символов):");
            if (key == null || key.length() < 16) {
                JOptionPane.showMessageDialog(this, "Ключ слишком короткий", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new TaskWorker(() -> {
                StringBuilder data = new StringBuilder();
                for (FurnitureSet fs : listRepo.getAll()) data.append(fs).append("\n");
                String enc = EncryptionHandler.encrypt(data.toString(), key);
                try (BufferedWriter bw = new BufferedWriter(new FileWriter("encrypted.txt"))) {
                    bw.write(enc);
                } catch (IOException ex) {
                    System.out.println("Ошибка: " + ex.getMessage());
                }
            }, status, "Зашифровано в encrypted.txt").execute();
        } else if (choice == 1) {
            String key = JOptionPane.showInputDialog(this, "Введите ключ:");
            if (key == null) return;
            try (BufferedReader br = new BufferedReader(new FileReader("encrypted.txt"))) {
                String dec = EncryptionHandler.decrypt(br.readLine(), key);
                JOptionPane.showMessageDialog(this, "Расшифровано:\n" + dec, "Результат", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onArchive() {
        new TaskWorker(() -> Archiver.zipFile("furniture.txt", "furniture.zip"),
                status, "Архив furniture.zip создан").execute();
    }

    private void onSortPrice() {
        List<FurnitureSet> list = listRepo.getAll();
        list.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        tableModel.setData(list);
        status.setText("Сортировка по цене");
    }

    private void onSortDate() {
        List<FurnitureSet> list = listRepo.getAll();
        list.sort((a, b) -> b.getReleaseDate().compareTo(a.getReleaseDate()));
        tableModel.setData(list);
        status.setText("Сортировка по дате");
    }
}