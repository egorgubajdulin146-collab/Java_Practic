package ru.gubaidulin.lab04;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ListOperations {
    private ListOperations() {
    }

    public static <T, P> List<P> map(List<T> values, Function<? super T, ? extends P> function) {
        List<P> result = new ArrayList<>();
        for (T value : values) {
            result.add(function.apply(value));
        }
        return result;
    }

    public static <T> List<T> filter(List<T> values, Predicate<? super T> predicate) {
        List<T> result = new ArrayList<>();
        for (T value : values) {
            if (predicate.test(value)) {
                result.add(value);
            }
        }
        return result;
    }

    public static <T> T reduce(List<T> values, T initial, BinaryOperator<T> combine) {
        T result = Objects.requireNonNull(initial, "Начальное значение обязательно");
        for (T value : values) {
            result = Objects.requireNonNull(combine.apply(result, value), "Операция вернула null");
        }
        return result;
    }

    public static <T, P> P collect(List<T> values, Supplier<P> factory,
                                   BiConsumer<? super P, ? super T> add) {
        P result = factory.get();
        for (T value : values) {
            add.accept(result, value);
        }
        return result;
    }
}
