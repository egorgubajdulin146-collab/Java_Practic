package ru.gubaidulin.lab04;

import java.util.List;

public final class BoxOperations {
    // Закрывает создание экземпляров служебного класса.
    private BoxOperations() {
    }

    // Находит максимум в заполненных числовых коробках.
    public static double max(List<? extends Box<? extends Number>> boxes) {
        if (boxes.isEmpty() || boxes.stream().anyMatch(box -> !box.isFull())) {
            throw new IllegalArgumentException("Нужна хотя бы одна коробка, и все коробки должны быть заполнены");
        }
        double maximum = Double.NEGATIVE_INFINITY;
        for (Box<? extends Number> box : boxes) {
            maximum = Math.max(maximum, box.peek().doubleValue());
        }
        return maximum;
    }

}
