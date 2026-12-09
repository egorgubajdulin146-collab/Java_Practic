package ru.gubaidulin.lab04;

@FunctionalInterface
public interface ComparableValue<T> {
    int compare(T other);
}
