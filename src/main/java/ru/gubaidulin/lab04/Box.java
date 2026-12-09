package ru.gubaidulin.lab04;

import java.util.Objects;

public final class Box<T> {
    private T value;

    // Создаёт пустую коробку.
    public Box() {
    }

    // Кладёт объект в коробку, если она свободна.
    public void put(T value) {
        if (isFull()) {
            throw new IllegalStateException("Коробка уже заполнена");
        }
        this.value = Objects.requireNonNull(value, "В коробку нужно положить объект");
    }

    // Возвращает объект и освобождает коробку.
    public T take() {
        T result = value;
        value = null;
        return result;
    }

    // Проверяет, есть ли объект внутри.
    public boolean isFull() {
        return value != null;
    }

    // Возвращает объект без извлечения.
    T peek() {
        return value;
    }

    // Возвращает текст с состоянием коробки.
    @Override
    public String toString() {
        return isFull() ? "Коробка [" + value + "]" : "Пустая коробка";
    }
}
