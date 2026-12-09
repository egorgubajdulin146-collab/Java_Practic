package ru.gubaidulin.lab04;

@FunctionalInterface
public interface ComparableValue<T> {
    // Возвращает целочисленный результат сравнения с другим объектом.
    int compare(T other);
}
