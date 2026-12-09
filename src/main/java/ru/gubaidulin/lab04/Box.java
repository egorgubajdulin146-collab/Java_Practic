package ru.gubaidulin.lab04;

import java.util.Objects;

public final class Box<T> {
    private T value;

    public Box() {
    }

    public void put(T value) {
        if (isFull()) {
            throw new IllegalStateException("Коробка уже заполнена");
        }
        this.value = Objects.requireNonNull(value, "В коробку нужно положить объект");
    }

    public T take() {
        T result = value;
        value = null;
        return result;
    }

    public boolean isFull() {
        return value != null;
    }

    T peek() {
        return value;
    }

    @Override
    public String toString() {
        return isFull() ? "Коробка [" + value + "]" : "Пустая коробка";
    }
}
