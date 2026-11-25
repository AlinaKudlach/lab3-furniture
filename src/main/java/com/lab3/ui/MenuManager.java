package com.lab3.ui;

import com.lab3.builder.*;
import com.lab3.model.FurnitureSet;
import com.lab3.repository.AbstractRepository;
import com.lab3.service.*;
import com.lab3.singleton.FileSingleton;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MenuManager {
    private Scanner scanner = new Scanner(System.in);
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
    private FileSingleton db;

    public void start(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo, FileSingleton db) {
        this.db = db;

        while (true) {
            System.out.println("\nМЕНЮ:");
            System.out.println("1. Вывести List");
            System.out.println("2. Вывести Map");
            System.out.println("3. Добавить");
            System.out.println("4. Удалить по ID");
            System.out.println("5. Сортировать по цене");
            System.out.println("6. Сортировать по дате");
            System.out.println("7. Сохранить в XML (DOM)");
            System.out.println("8. Загрузить из XML (DOM)");
            System.out.println("9. Загрузить из XML (SAX)");
            System.out.println("10. Сохранить в XML (StAX)");
            System.out.println("11. Загрузить из XML (StAX)");
            System.out.println("12. Сохранить в JSON");
            System.out.println("13. Загрузить из JSON");
            System.out.println("14. Зашифровать данные");
            System.out.println("15. Расшифровать данные");
            System.out.println("16. Архивировать TXT в ZIP");
            System.out.println("17. Загрузить из TXT");
            System.out.println("18. Сохранить в TXT");
            System.out.println("19. MD5-хеширование пароля");
            System.out.println("20. Создать гарнитур через Builder");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1": printAll(listRepo.getAll()); break;
                case "2": printAll(mapRepo.getAll()); break;
                case "3": addItem(listRepo, mapRepo); break;
                case "4": deleteItem(listRepo, mapRepo); break;
                case "5": sortByPrice(listRepo); break;
                case "6": sortByDateDesc(listRepo); break;
                case "7": XmlHandler.writeToXmlDOM("furniture.xml", listRepo.getAll()); break;
                case "8": loadFromXmlDOM(listRepo, mapRepo); break;
                case "9": loadFromXmlSAX(listRepo, mapRepo); break;
                case "10": XmlHandler.writeToXmlStAX("furniture.xml", listRepo.getAll()); break;
                case "11": loadFromXmlStAX(listRepo, mapRepo); break;
                case "12": JsonHandler.writeToJson("furniture.json", listRepo.getAll()); break;
                case "13": loadFromJson(listRepo, mapRepo); break;
                case "14": encryptData(listRepo); break;
                case "15": decryptData(); break;
                case "16": Archiver.zipFile("furniture.txt", "furniture.zip"); break;
                case "17": loadFromTxt(listRepo, mapRepo); break;
                case "18":
                    db.getAll().clear();
                    db.getAll().addAll(listRepo.getAll());
                    db.save();
                    System.out.println("Данные сохранены в TXT через Singleton.");
                    break;
                case "19": md5Hash(); break;
                case "20": createWithBuilder(listRepo, mapRepo); break;
                case "0":
                    System.out.println("Выход.");
                    return;
                default: System.out.println("Неверный ввод.");
            }
        }
    }

    private String chooseFromSet(Set<String> options, String prompt) {
        List<String> list = new ArrayList<>(options);
        System.out.println(prompt);
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i));
        }
        System.out.print("Выбор: ");
        int choice = Integer.parseInt(scanner.nextLine());
        if (choice < 1 || choice > list.size()) {
            return list.get(0);
        }
        return list.get(choice - 1);
    }

    private void md5Hash() {
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();
        String hash = EncryptionHandler.md5(password);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("md5.txt", true))) {
            bw.write("Пароль: " + password + " | MD5: " + hash);
            bw.newLine();
            System.out.println("Хеш добавлен в md5.txt");
        } catch (IOException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }

    private void createWithBuilder(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        System.out.println("Тип гарнитура:");
        System.out.println("1. Кухня");
        System.out.println("2. Спальня");
        System.out.println("3. Гостиная");
        System.out.print("Выбор: ");
        String type = scanner.nextLine();

        System.out.print("Название: ");
        String name = scanner.nextLine();

        String material = chooseFromSet(db.getMaterials(), "Выберите материал:");

        System.out.print("Цена: ");
        double price = Double.parseDouble(scanner.nextLine());

        FurnitureSetBuilder builder;
        switch (type) {
            case "1": builder = new KitchenBuilder(name, material, price); break;
            case "2": builder = new BedroomBuilder(name, material, price); break;
            case "3": builder = new LivingRoomBuilder(name, material, price); break;
            default:
                System.out.println("Неверный тип.");
                return;
        }

        FactoryDirector director = new FactoryDirector();
        FurnitureSet item = director.build(builder);

        System.out.print("Введите ID для нового гарнитура: ");
        int id = Integer.parseInt(scanner.nextLine());
        item.setId(id);

        listRepo.add(item);
        mapRepo.add(item);
        System.out.println("Создано через Builder: " + item);
    }

    private void loadFromTxt(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        List<FurnitureSet> loaded = db.getAll();
        if (loaded.isEmpty()) {
            System.out.println("Файл пуст или не найден.");
            return;
        }
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        System.out.println("Загружено из TXT: " + loaded.size());
    }

    private void loadFromXmlDOM(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        List<FurnitureSet> loaded = XmlHandler.readFromXmlDOM("furniture.xml");
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        System.out.println("Загружено из XML (DOM): " + loaded.size());
    }

    private void loadFromXmlSAX(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        List<FurnitureSet> loaded = XmlHandler.readFromXmlSAX("furniture.xml");
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        System.out.println("Загружено из XML (SAX): " + loaded.size());
    }

    private void loadFromXmlStAX(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        List<FurnitureSet> loaded = XmlHandler.readFromXmlStAX("furniture.xml");
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        System.out.println("Загружено из XML (StAX): " + loaded.size());
    }

    private void loadFromJson(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        List<FurnitureSet> loaded = JsonHandler.readFromJson("furniture.json");
        for (FurnitureSet item : loaded) {
            listRepo.add(item);
            mapRepo.add(item);
        }
        System.out.println("Загружено из JSON: " + loaded.size());
    }

    private void printAll(List<FurnitureSet> items) {
        if (items.isEmpty()) {
            System.out.println("Список пуст.");
            return;
        }
        items.forEach(System.out::println);
    }

    private void addItem(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        try {
            System.out.print("ID: "); int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Название: "); String name = scanner.nextLine();
            String type = chooseFromSet(db.getTypes(), "Выберите тип:");
            String material = chooseFromSet(db.getMaterials(), "Выберите материал:");
            System.out.print("Цена: "); double price = Double.parseDouble(scanner.nextLine());
            System.out.print("Дата (дд-мм-гггг): "); Date date = dateFormat.parse(scanner.nextLine());
            FurnitureSet item = new FurnitureSet(id, name, type, material, price, date);
            listRepo.add(item);
            mapRepo.add(item);
            System.out.println("Добавлено!");
        } catch (Exception e) {
            System.out.println("Ошибка ввода.");
        }
    }

    private void deleteItem(AbstractRepository<FurnitureSet> listRepo, AbstractRepository<FurnitureSet> mapRepo) {
        System.out.print("Введите ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            listRepo.delete(id);
            mapRepo.delete(id);
            System.out.println("Удалено.");
        } catch (Exception e) {
            System.out.println("Ошибка ID.");
        }
    }

    private void sortByPrice(AbstractRepository<FurnitureSet> repo) {
        List<FurnitureSet> list = new ArrayList<>(repo.getAll());
        list.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        printAll(list);
    }

    private void sortByDateDesc(AbstractRepository<FurnitureSet> repo) {
        List<FurnitureSet> list = new ArrayList<>(repo.getAll());
        list.sort((a, b) -> b.getReleaseDate().compareTo(a.getReleaseDate()));
        printAll(list);
    }

    private void encryptData(AbstractRepository<FurnitureSet> repo) {
        System.out.print("Ключ (16 символов): ");
        String key = scanner.nextLine();
        StringBuilder data = new StringBuilder();
        for (FurnitureSet item : repo.getAll()) data.append(item).append("\n");
        String enc = EncryptionHandler.encrypt(data.toString(), key);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("encrypted.txt"))) {
            bw.write(enc);
            System.out.println("Зашифровано.");
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void decryptData() {
        System.out.print("Ключ: ");
        String key = scanner.nextLine();
        try (BufferedReader br = new BufferedReader(new FileReader("encrypted.txt"))) {
            System.out.println("Расшифровано:\n" + EncryptionHandler.decrypt(br.readLine(), key));
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}