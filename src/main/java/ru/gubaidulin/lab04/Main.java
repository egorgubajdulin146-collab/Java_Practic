package ru.gubaidulin.lab04;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

public final class Main {
    private final Scanner scanner;
    private boolean endOfInput;

    // Сохраняет сканер для чтения команд и данных.
    public Main(Scanner scanner) {
        this.scanner = scanner;
    }

    // Создаёт консольную программу и запускает меню.
    public static void main(String[] args) {
        new Main(new Scanner(System.in)).run();
    }

    // Показывает меню и обрабатывает команды до выхода.
    private void run() {
        System.out.println("""
                Лабораторная работа №4. Обобщённые типы
                1 — 1.1 Коробка
                2 — 1.3 Сравнимое
                3 — 2.2 Максимум
                4 — 3.1 Функция
                5 — 3.2 Фильтр
                6 — 3.3 Сокращение
                7 — 3.4 Коллекционирование
                0 — выход""");
        while (!endOfInput) {
            System.out.print("Выберите пункт: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                switch (scanner.nextLine().strip()) {
                    case "0" -> { return; }
                    case "1" -> demonstrateBox();
                    case "2" -> demonstrateComparison();
                    case "3" -> demonstrateMaximum();
                    case "4" -> demonstrateMap();
                    case "5" -> demonstrateFilter();
                    case "6" -> demonstrateReduce();
                    case "7" -> demonstrateCollect();
                    default -> System.out.println("Введите номер от 0 до 7.");
                }
            } catch (EndOfInput exception) {
                endOfInput = true;
            }
        }
    }

    // Демонстрирует заполнение, повторную запись и извлечение.
    private void demonstrateBox() {
        Box<Integer> box = new Box<>();
        int value = read("Целое число (пример: 3): ", Integer::parseInt);
        box.put(value);
        System.out.println(box);
        try {
            box.put(value);
        } catch (IllegalStateException exception) {
            System.out.println(exception.getMessage());
        }
        takeAndPrint(box);
        System.out.println("Заполнена: " + box.isFull());
    }

    // Извлекает число из коробки и выводит его.
    private static void takeAndPrint(Box<Integer> box) {
        System.out.println("Извлечено: " + box.take());
    }

    // Сравнивает два числа через обобщённый интерфейс.
    private void demonstrateComparison() {
        int first = read("Первое целое число: ", Integer::parseInt);
        int second = read("Второе целое число: ", Integer::parseInt);
        ComparableValue<Integer> number = other -> Integer.compare(first, other);
        System.out.println("Результат сравнения: " + number.compare(second));
    }

    // Ищет максимум среди коробок трёх числовых типов.
    private void demonstrateMaximum() {
        int integer = read("Значение коробки Integer: ", Integer::parseInt);
        long longInteger = read("Значение коробки Long: ", Long::parseLong);
        double decimal = read("Значение коробки Double (дробная часть через точку): ", Main::parseFiniteDouble);
        Box<Integer> first = new Box<>();
        Box<Long> second = new Box<>();
        Box<Double> third = new Box<>();
        first.put(integer);
        second.put(longInteger);
        third.put(decimal);
        System.out.println("Максимум: " + BoxOperations.max(List.of(first, second, third)));
    }

    // Показывает три примера преобразования списков.
    private void demonstrateMap() {
        List<String> words = readWords("Строки через пробел (пример: qwerty asdfg zx): ");
        List<Integer> numbers = readInts();
        List<int[]> arrays = readGroups();
        System.out.println("Длины строк: " + ListOperations.map(words, String::length));
        System.out.println("Модули чисел: " + ListOperations.map(numbers, value -> Math.abs((long) value)));
        System.out.println("Максимумы массивов: "
                + ListOperations.map(arrays, array -> Arrays.stream(array).max().orElseThrow()));
    }

    // Показывает три примера фильтрации списков.
    private void demonstrateFilter() {
        List<String> words = readWords("Строки через пробел (пример: qwerty asdfg zx): ");
        List<Integer> numbers = readInts();
        List<int[]> arrays = readGroups();
        System.out.println("Строки длиной от трёх символов: "
                + ListOperations.filter(words, word -> word.length() >= 3));
        System.out.println("Неположительные числа: " + ListOperations.filter(numbers, value -> value <= 0));
        List<int[]> filtered = ListOperations.filter(arrays, array -> Arrays.stream(array).noneMatch(value -> value > 0));
        System.out.println("Массивы без положительных чисел: " + ListOperations.map(filtered, Arrays::toString));
    }

    // Объединяет строки, суммирует числа и считает элементы.
    private void demonstrateReduce() {
        List<String> words = readWords("Строки через пробел (пример: qwerty asdfg zx): ");
        List<Integer> numbers = readInts();
        List<int[]> groups = readGroups();
        String joined = ListOperations.reduce(words, "", String::concat);
        long sum = ListOperations.reduce(ListOperations.map(numbers, Integer::longValue), 0L, Long::sum);
        List<List<Integer>> lists = ListOperations.map(groups, group -> Arrays.stream(group).boxed().toList());
        long count = ListOperations.reduce(ListOperations.map(lists, list -> (long) list.size()), 0L, Long::sum);
        System.out.println("Объединённая строка: «" + joined + "»");
        System.out.println("Сумма: " + sum);
        System.out.println("Всего элементов в списках: " + count);
    }

    // Группирует числа и строки и удаляет повторы.
    private void demonstrateCollect() {
        List<Integer> numbers = readInts();
        List<String> words = readWords("Строки для группировки (пример: qwerty asdfg zx qw): ");
        List<String> repeated = readWords("Строки для удаления повторов (пример: qwerty asdfg qwerty qw): ");

        List<List<Integer>> bySign = ListOperations.collect(numbers,
                () -> List.of(new ArrayList<Integer>(), new ArrayList<Integer>()),
                (groups, value) -> {
                    if (value > 0) {
                        groups.get(0).add(value);
                    } else if (value < 0) {
                        groups.get(1).add(value);
                    }
                });
        Map<Integer, List<String>> byLength = ListOperations.collect(words, LinkedHashMap::new,
                (groups, word) -> groups.computeIfAbsent(word.length(), key -> new ArrayList<>()).add(word));
        LinkedHashSet<String> unique = ListOperations.collect(repeated, LinkedHashSet::new, LinkedHashSet::add);
        System.out.println("Положительные числа: " + bySign.get(0));
        System.out.println("Отрицательные числа: " + bySign.get(1));
        System.out.println("Строки по длинам: " + byLength);
        System.out.println("Строки без повторов: " + unique);
    }

    // Читает слова, разделённые пробельными символами.
    private List<String> readWords(String prompt) {
        return read(prompt, line -> line.isEmpty() ? List.of() : List.of(line.split("\\s+")));
    }

    // Читает строку целых чисел и возвращает список.
    private List<Integer> readInts() {
        return read("Целые числа через пробел (пример: 1 -3 7): ", line -> {
            List<Integer> values = new ArrayList<>();
            for (int value : parseArray(line)) {
                values.add(value);
            }
            return values;
        });
    }

    // Читает группы целых чисел, разделённые символом |.
    private List<int[]> readGroups() {
        return read("Группы целых чисел через | (пример: 1 -3 7 | -5 0 | -8 -2): ", line -> {
            List<int[]> groups = new ArrayList<>();
            if (!line.isEmpty()) {
                for (String part : line.split("\\|", -1)) {
                    int[] values = parseArray(part.strip());
                    if (values.length == 0) {
                        throw new IllegalArgumentException("группы между разделителями должны содержать числа.");
                    }
                    groups.add(values);
                }
            }
            return groups;
        });
    }

    // Разбирает строку целых чисел в массив.
    private static int[] parseArray(String line) {
        if (line.isEmpty()) {
            return new int[0];
        }
        return Arrays.stream(line.split("\\s+")).mapToInt(Integer::parseInt).toArray();
    }

    // Читает дробное число и проверяет его конечность.
    private static double parseFiniteDouble(String line) {
        double value = Double.parseDouble(line);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("нужно конечное число.");
        }
        return value;
    }

    // Повторяет ввод, пока строка не пройдёт проверку.
    private <T> T read(String prompt, Function<String, T> parse) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new EndOfInput();
            }
            try {
                return parse.apply(scanner.nextLine().strip());
            } catch (NumberFormatException exception) {
                System.out.println("Некорректное число. Проверьте формат и диапазон.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Некорректный ввод: " + exception.getMessage());
            }
        }
    }

    private static final class EndOfInput extends RuntimeException {
    }

    // Возвращает краткое описание консольной программы.
    @Override
    public String toString() {
        return "Консоль лабораторной работы №4";
    }
}
