package com.exasol.assertj.resultset;

import java.util.Objects;
import java.util.regex.Pattern;
import org.assertj.core.api.Condition;

public final class TestConditions {
    private TestConditions() {
    }

    public static <T> Condition<T> equalTo(final T expected) {
        return new Condition<>(actual -> Objects.equals(actual, expected), "equal to %s", expected);
    }

    public static Condition<String> endsWith(final String suffix) {
        return new Condition<>(actual -> actual != null && actual.endsWith(suffix), "ending with %s", suffix);
    }

    public static Condition<String> startsWith(final String prefix) {
        return new Condition<>(actual -> actual != null && actual.startsWith(prefix), "starting with %s", prefix);
    }

    public static Condition<String> containsString(final String value) {
        return new Condition<>(actual -> actual != null && actual.contains(value), "containing %s", value);
    }

    public static <T extends Comparable<? super T>> Condition<T> greaterThan(final T value) {
        return new Condition<>(actual -> actual != null && actual.compareTo(value) > 0, "greater than %s", value);
    }

    public static <T> Condition<T> anything() {
        return new Condition<>(actual -> true, "anything");
    }

    public static Condition<String> matchesPattern(final String regex) {
        return new Condition<>(actual -> actual != null && Pattern.matches(regex, actual), "matching %s", regex);
    }
}
