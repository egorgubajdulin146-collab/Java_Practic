package ru.gubaidulin.lab04;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class Main {
    private static final Function<String, Integer> INTEGER_PARSER = new Function<>() {
        // Преобразует строку в Integer.
        @Override
        public Integer apply(String line) {
            return Integer.parseInt(line);
        }
    };

    private static final Function<String, Long> LONG_PARSER = new Function<>() {
        // Преобразует строку в Long.
        @Override
        public Long apply(String line) {
            return Long.parseLong(line);
        }
    };

    private static final Function<String, Double> DOUBLE_PARSER = new Function<>() {
        // Преобразует строку в Double.
        @Override
        public Double apply(String line) {
            return parseFiniteDouble(line);
        }
    };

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
                    case "0":
                        return;
                    case "1":
                        demonstrateBox();
                        break;
                    case "2":
                        demonstrateComparison();
                        break;
                    case "3":
                        demonstrateMaximum();
                        break;
                    case "4":
                        demonstrateMap();
                        break;
                    case "5":
                        demonstrateFilter();
                        break;
                    case "6":
                        demonstrateReduce();
                        break;
                    case "7":
                        demonstrateCollect();
                        break;
                    default:
                        System.out.println("Введите номер от 0 до 7.");
                        break;
                }
            } catch (EndOfInput exception) {
                endOfInput = true;
            }
        }
    }

    // Демонстрирует заполнение, повторную запись и извлечение.
    private void demonstrateBox() {
        Box<Integer> box = new Box<>();
        int value = read("Целое число (пример: 3): ", INTEGER_PARSER);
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
        int first = read("Первое целое число: ", INTEGER_PARSER);
        int second = read("Второе целое число: ", INTEGER_PARSER);
        ComparableValue<Integer> number = new ComparableValue<>() {
            // Сравнивает запомненное первое число с аргументом.
            @Override
            public int compare(Integer other) {
                return Integer.compare(first, other);
            }
        };
        System.out.println("Результат сравнения: " + number.compare(second));
    }

    // Ищет максимум среди коробок трёх числовых типов.
    private void demonstrateMaximum() {
        int integer = read("Значение коробки Integer: ", INTEGER_PARSER);
        long longInteger = read("Значение коробки Long: ", LONG_PARSER);
        double decimal = read("Значение коробки Double (дробная часть через точку): ", DOUBLE_PARSER);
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
        List<Integer> lengths = ListOperations.map(words, new Function<>() {
            // Вычисляет длину слова.
            @Override
            public Integer apply(String word) {
                return word.length();
            }
        });
        List<Long> absoluteValues = ListOperations.map(numbers, new Function<>() {
            // Расширяет число до long, чтобы обработать минимальный int.
            @Override
            public Long apply(Integer value) {
                return Math.abs((long) value);
            }
        });
        List<Integer> maxima = ListOperations.map(arrays, new Function<>() {
            // Ищет максимум в непустой группе.
            @Override
            public Integer apply(int[] array) {
                int maximum = array[0];
                for (int value : array) {
                    maximum = Math.max(maximum, value);
                }
                return maximum;
            }
        });
        System.out.println("Длины строк: " + lengths);
        System.out.println("Модули чисел: " + absoluteValues);
        System.out.println("Максимумы массивов: " + maxima);
    }

    // Показывает три примера фильтрации списков.
    private void demonstrateFilter() {
        List<String> words = readWords("Строки через пробел (пример: qwerty asdfg zx): ");
        List<Integer> numbers = readInts();
        List<int[]> arrays = readGroups();
        List<String> longWords = ListOperations.filter(words, new Predicate<>() {
            // Оставляет слова длиной от трёх символов.
            @Override
            public boolean test(String word) {
                return word.length() >= 3;
            }
        });
        List<Integer> nonPositive = ListOperations.filter(numbers, new Predicate<>() {
            // Оставляет отрицательные числа и ноль.
            @Override
            public boolean test(Integer value) {
                return value <= 0;
            }
        });
        List<int[]> filtered = ListOperations.filter(arrays, new Predicate<>() {
            // Отклоняет массив при первом положительном числе.
            @Override
            public boolean test(int[] array) {
                for (int value : array) {
                    if (value > 0) {
                        return false;
                    }
                }
                return true;
            }
        });
        System.out.println("Строки длиной от трёх символов: " + longWords);
        System.out.println("Неположительные числа: " + nonPositive);
        System.out.println("Массивы без положительных чисел: " + Arrays.deepToString(filtered.toArray()));
    }

    // Объединяет строки, суммирует числа и считает элементы.
    private void demonstrateReduce() {
        List<String> words = readWords("Строки через пробел (пример: qwerty asdfg zx): ");
        List<Integer> numbers = readInts();
        List<int[]> groups = readGroups();
        String joined = ListOperations.reduce(words, "", new BinaryOperator<>() {
            // Дописывает очередное слово.
            @Override
            public String apply(String result, String word) {
                return result + word;
            }
        });
        BinaryOperator<Long> addition = new BinaryOperator<>() {
            // Складывает два числа.
            @Override
            public Long apply(Long total, Long value) {
                return total + value;
            }
        };
        List<Long> values = new ArrayList<>();
        for (int number : numbers) {
            values.add((long) number);
        }
        long sum = ListOperations.reduce(values, 0L, addition);

        List<List<Integer>> lists = new ArrayList<>();
        for (int[] group : groups) {
            lists.add(toList(group));
        }
        List<Long> sizes = ListOperations.map(lists, new Function<>() {
            // Возвращает количество элементов вложенного списка.
            @Override
            public Long apply(List<Integer> list) {
                return (long) list.size();
            }
        });
        long count = ListOperations.reduce(sizes, 0L, addition);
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
                new Supplier<List<List<Integer>>>() {
                    // Создаёт контейнер для результата.
                    @Override
                    public List<List<Integer>> get() {
                        return List.of(new ArrayList<>(), new ArrayList<>());
                    }
                },
                new BiConsumer<List<List<Integer>>, Integer>() {
                    // Распределяет числа по знаку и пропускает ноль.
                    @Override
                    public void accept(List<List<Integer>> groups, Integer value) {
                        if (value > 0) {
                            groups.get(0).add(value);
                        } else if (value < 0) {
                            groups.get(1).add(value);
                        }
                    }
                });
        Map<Integer, List<String>> byLength = ListOperations.collect(words,
                new Supplier<Map<Integer, List<String>>>() {
                    // Создаёт контейнер для результата.
                    @Override
                    public Map<Integer, List<String>> get() {
                        return new LinkedHashMap<>();
                    }
                },
                new BiConsumer<Map<Integer, List<String>>, String>() {
                    // Добавляет слово в список для его длины.
                    @Override
                    public void accept(Map<Integer, List<String>> groups, String word) {
                        int length = word.length();
                        if (!groups.containsKey(length)) {
                            groups.put(length, new ArrayList<>());
                        }
                        groups.get(length).add(word);
                    }
                });
        LinkedHashSet<String> unique = ListOperations.collect(repeated,
                new Supplier<LinkedHashSet<String>>() {
                    // Создаёт контейнер для результата.
                    @Override
                    public LinkedHashSet<String> get() {
                        return new LinkedHashSet<>();
                    }
                },
                new BiConsumer<LinkedHashSet<String>, String>() {
                    // Добавляет слово, если его ещё нет в множестве.
                    @Override
                    public void accept(LinkedHashSet<String> groups, String word) {
                        groups.add(word);
                    }
                });
        System.out.println("Положительные числа: " + bySign.get(0));
        System.out.println("Отрицательные числа: " + bySign.get(1));
        System.out.println("Строки по длинам: " + byLength);
        System.out.println("Строки без повторов: " + unique);
    }

    // Читает слова, разделённые пробельными символами.
    private List<String> readWords(String prompt) {
        String line = readLine(prompt);
        return line.isEmpty() ? List.of() : List.of(line.split("\\s+"));
    }

    // Переносит числа из массива в список.
    private static List<Integer> toList(int[] array) {
        List<Integer> values = new ArrayList<>();
        for (int value : array) {
            values.add(value);
        }
        return values;
    }

    // Читает строку целых чисел и возвращает список.
    private List<Integer> readInts() {
        return read("Целые числа через пробел (пример: 1 -3 7): ", new Function<>() {
            // Разбирает числа и упаковывает их в список.
            @Override
            public List<Integer> apply(String line) {
                return toList(parseArray(line));
            }
        });
    }

    // Читает группы целых чисел, разделённые символом |.
    private List<int[]> readGroups() {
        return read("Группы целых чисел через | (пример: 1 -3 7 | -5 0 | -8 -2): ", new Function<>() {
            // Разбирает и проверяет каждую группу.
            @Override
            public List<int[]> apply(String line) {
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
            }
        });
    }

    // Разбирает строку целых чисел в массив.
    private static int[] parseArray(String line) {
        if (line.isEmpty()) {
            return new int[0];
        }
        String[] parts = line.split("\\s+");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            values[i] = Integer.parseInt(parts[i]);
        }
        return values;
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
            try {
                return parse.apply(readLine(prompt));
            } catch (NumberFormatException exception) {
                System.out.println("Некорректное число. Проверьте формат и диапазон.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Некорректный ввод: " + exception.getMessage());
            }
        }
    }

    // Читает строку или сообщает меню о конце ввода.
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new EndOfInput();
        }
        return scanner.nextLine().strip();
    }

    private static final class EndOfInput extends RuntimeException {
    }

    // Возвращает краткое описание консольной программы.
    @Override
    public String toString() {
        return "Консоль лабораторной работы №4";
    }
}
