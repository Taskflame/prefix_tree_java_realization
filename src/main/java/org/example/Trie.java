package org.example;

import java.util.Arrays;
import java.util.AbstractList;
import java.util.List;
import java.util.Locale;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;


public class Trie {

    private static class Node {
        Node[] children = new Node[ALPHABET_SIZE]; // создаём массива ссылок на дочерние узлы
        boolean terminal; // флаг-проверка того, а заканчивается ли в текущем узле слово
    }

    private static final int ALPHABET_SIZE = 26; // константный размер английского алфавита
    private final Node root = new Node();

    // вставка
    public void insert(String word) {
        String w = normalizeWord(word);

        Node current = root; // начало обхода с корня

        for (int i=0; i<w.length(); i++){
            char c = w.charAt(i); // берём текущий символ
            int idx = charToIndex(c); // перевод символа a,..,z -> 0,...,25
            if (current.children[idx] == null){
                current.children[idx] = new Node();} // если по текущей букве нету ребёнка, то создаём новый узел
            current = current.children[idx]; // переходим на узел ребёнка, и уже далее от него производим все взаимодейтсвия заного. (так и строется дерево)
        }
        current.terminal = true; // флаг того, что на данном этапе заканчивается слово
    }

    // переводчик символа в индекс
    private int charToIndex(char c) {
        return c - 'a'; // 'a' - 'a' = 0, 'b' - 'a' = 1 и т.д.
    }

    // проверка на наличие слова
    public boolean contains(String word) {
        String w = normalizeWord(word);

        Node node = traverse(w);
        return node != null && node.terminal; // возвращаем rue только если дошли до узла и он обозначен как конец слова (true).
    }

    // проверка существования пути по конкретным буквам
    private Node traverse(String s) {
        Node current = root;
        for (int i = 0; i < s.length(); i++) {
            int idx = charToIndex(s.charAt(i));
            Node next = current.children[idx];
            if (next==null) {
                return null;
            }
            current = next;
        }
        return current;
    }

    // Нормализация слова
    private String normalizeWord(String word) {
        if (word == null) {
            throw new IllegalArgumentException("Слово не может быть null");
        }
        String trimmed = word.trim(); // обрезаем пробелы по краям у слова
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Слово не может быть пустой строкой");
        }
        String lower = trimmed.toLowerCase(Locale.ROOT); // перевод в нижний регистр слова для оптимального поиска. Locale.ROOT - универсальная локаль.

        // проверка, что только от a до z
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (c < 'a' || c > 'z') {
                throw new IllegalArgumentException(
                        "Допускаются только буквы английского алфавита a-z. " +
                                "Найден символ: '" + c + "'"
                );
            }
        }
        return lower;
    }

    // проверка, есть ли слова с текущим префиксом
    public boolean startsWith(String prefix) {
        String p = normalizeWord(prefix);

        Node node = traverse(p); // если смогли по символам пройти до узла префикса - такой префикс есть
        return node != null; // если дошли до узла -> есть поддерево, где могут быть слова с таким префиксом
    }

    // все слова по префиксу
    public List<String> getByPrefix(String prefix) {

        if (prefix == null || prefix.trim().isEmpty()) {
            // вернуть все слова в дереве
            StringList result = new StringList();
            dfs(root, new StringBuilder(), result);
            return result;
        }


        String p = normalizeWord(prefix);

        Node node = traverse(p);
        StringList result = new StringList();

        if (node == null) {
            return result;
        }

        StringBuilder current = new StringBuilder(p); // StringBuilder - создаём один объект с возможностью замены его содержимого
        dfs(node, current, result); // обращаемся к обходу дерева по префиксам, который и выведет нам запрашиваемые по конкретному префиксу результаты
        return result;
    }

    // самописный динамичекий массив строк
    private static class StringList extends AbstractList<String> {

        private static final int DEFAULT_CAPACITY = 10; // начальный размер массива, выделяем память под 10 элементов(просто так захотелось)
        private String[] data; // основной массив строк для хранения списка
        private int size; // сколько элементов пользователь добавил в список

        public StringList(){
            this.data = new String[DEFAULT_CAPACITY];
            this.size = 0;
        }

        private void ensureCapacity(int minCapacity) { // "расширитель" массива
            if (minCapacity <= data.length) {
                return;
            }
            int newCapacity = Math.max(data.length * 2, minCapacity); // увеличиваем массив в 2 раза. Если minCapacity гораздо больше, чем 2 * length, берём minCapacity
            data = Arrays.copyOf(data, newCapacity); // Arrays.copyOf - создаёт новый массив длины newCapacity -> копирует туда все старые элементы -> заполняет оставшиеся элементы null
        }

        public void addWord(String word) {
            ensureCapacity(size + 1); // делаем "задаток" для того, что уберётся хотя бы size + 1 элементов
            data[size++] = word; // кладём слово в массив в первую свободную ячейку (сама запись элемента)
        }

        @Override
        public String get(int index){
            if (index < 0 || index >= size){
                throw new IndexOutOfBoundsException(
                        "Index: " + index + ", Size: " + size
                );
            }
            return data[index];
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public boolean add(String s) {
            addWord(s);
            return true;
        }

    }

    // рекурсивный обход поддерева
    private void dfs(Node node, StringBuilder current, StringList result){
        if (node.terminal) {
            result.addWord(current.toString()); // добавляем текущее слово, которое соответствует пути от root/префикса до node (если это - конец слова)
        }

        for (int i = 0; i < ALPHABET_SIZE; i++ ) {
            Node child = node.children[i]; // конкретный ребёнок по букве с индексом i
            if ( child != null) {
                char c = (char) ('a' + i); // восстанавливаем ту букву, по которой сейчас спускаемся
                current.append(c);
                dfs(child, current, result); // рекурсивно спустились
                current.deleteCharAt(current.length() - 1); // откатили букву
            }
        }

    }

    // метод распечатки дерева
    public void printTree() {
        printPretty(root, "", true);
    }

    // способ вывода дерева
    private void printPretty(Node node, String prefix, boolean isTail) {
        if (node.terminal) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + "(word)");
        }

        for (int i = 0; i < ALPHABET_SIZE; i++) {
            Node child = node.children[i];
            if (child != null) {
                char c = (char) ('a' + i);
                System.out.println(prefix + (isTail ? "└── " : "├── ") + c);
                printPretty(child, prefix + (isTail ? "    " : "│   "), true);
            }
        }
    }

    // получение всех слов из Trie
    public List<String> getAllWords() {
        StringList result = new StringList();
        dfs(root, new StringBuilder(), result);
        return result;
    }

    // сохраняем слова в фаил
    public void saveToFile(String filename) {
        try (PrintWriter out = new PrintWriter(filename)) {
            List<String> words = getAllWords();
            for (String w : words) {
                out.println(w); // запись слова на текущем шаге в буфер PrintWriter
            }
            System.out.println("Дерево сохранено в файл: " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // загрузка trie из файла
    public void loadFromFile(String filename) {
        try (Scanner sc = new Scanner(new File(filename))) { // new File(filename) - сохраняем путьк файлу. new Scanner() - откываем фаил для чтения
            while (sc.hasNextLine()) {
                String w = sc.nextLine().trim();
                if (!w.isEmpty()) {
                    insert(w);
                }
            }
            System.out.println("Дерево загружено из файла: " + filename);
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }


}
