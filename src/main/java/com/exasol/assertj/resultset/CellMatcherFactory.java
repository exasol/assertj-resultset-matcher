package com.exasol.assertj.resultset;

import java.math.BigDecimal;
import java.util.Objects;

import org.assertj.core.api.Condition;

/**
 * This class builds AssertJ conditions for given cell values.
 */
public class CellMatcherFactory {
    private CellMatcherFactory() {
        // empty on purpose
    }

    /**
     * Build an AssertJ condition that matches values if they are equal to the given value.
     * 
     * @param expectedCellValue expected value / matcher
     * @param typeMatchMode     type match mode
     * @param fuzzyTolerance    tolerance for fuzzy matching numbers
     * @return built matcher
     */
    public static Condition<Object> cellMatcher(final Object expectedCellValue, final TypeMatchMode typeMatchMode,
            final BigDecimal fuzzyTolerance) {
        if (expectedCellValue == null) {
            return new Condition<>(Objects::isNull, "null value");
        } else {
            final FuzzyCellMatcher<Object> valueMatcher = FuzzyCellMatcher.fuzzilyEqualTo(expectedCellValue,
                    fuzzyTolerance);
            return buildTypeMatcher(expectedCellValue, typeMatchMode, valueMatcher);
        }
    }

    private static Condition<Object> buildTypeMatcher(final Object expectedCellValue, final TypeMatchMode typeMatchMode,
            final FuzzyCellMatcher<Object> valueMatcher) {
        switch (typeMatchMode) {
            // [impl->dsn~match-strict-cell-types~1]
            case STRICT:
                return new Condition<>(actual -> expectedCellValue.getClass().equals(actual == null ? null : actual.getClass())
                        && valueMatcher.matches(actual), "value with exact Java type");
            // [impl->dsn~match-safe-numeric-upcasts~1]
            case UPCAST_ONLY:
                final UpcastOnlyCellMatcher<Object> upcast = UpcastOnlyCellMatcher.isOnlyUpcastTo(expectedCellValue);
                return new Condition<>(actual -> upcast.matches(actual) && valueMatcher.matches(actual), "safely upcastable value");
            // [impl->dsn~match-values-without-java-type-checks~1]
            case NO_JAVA_TYPE_CHECK:
            default:
                return valueMatcher;
        }
    }
}
