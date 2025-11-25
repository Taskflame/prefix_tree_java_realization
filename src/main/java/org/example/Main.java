package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Trie t = new Trie();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("======== Trie Menu ========");
            System.out.println("1. Insert word");
            System.out.println("2. Contains word?");
            System.out.println("3. StartsWith prefix?");
            System.out.println("4. Get words by prefix");
            System.out.println("5. Exit");
            System.out.println("6. Print tree");
            System.out.println("7. Save Trie to file");
            System.out.println("8. Load Trie from file");

            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Введите число!");
                continue;
            }

            switch (choice) {

                case 1: {
                    System.out.print("Введите слово: ");
                    String w = sc.nextLine();
                    try {
                        t.insert(w);
                        System.out.println("✔ Вставлено.");
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;
                }

                case 2: {
                    System.out.print("Введите слово: ");
                    String w = sc.nextLine();
                    try {
                        boolean result = t.contains(w);
                        System.out.println("Результат: " + result);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;
                }

                case 3: {
                    System.out.print("Введите префикс: ");
                    String p = sc.nextLine();
                    try {
                        boolean result = t.startsWith(p);
                        System.out.println("Результат: " + result);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;
                }

                case 4: {
                    System.out.print("Введите префикс: ");
                    String p = sc.nextLine();
                    try {
                        List<String> list = t.getByPrefix(p);
                        System.out.println("Найденные слова: " + list);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;
                }

                case 5: {
                    System.out.println("Выход...");
                    return;
                }

                case 6: {
                    t.printTree();
                    break;
                }

                case 7: {
                    System.out.print("Введите имя файла: ");
                    String f = sc.nextLine();
                    t.saveToFile(f);
                    break;
                }

                case 8: {
                    System.out.print("Введите имя файла: ");
                    String f = sc.nextLine();
                    t.loadFromFile(f);
                    break;
                }

                default:
                    System.out.println("Неправильный выбор!");
            }

            System.out.println();
        }
    }
}

