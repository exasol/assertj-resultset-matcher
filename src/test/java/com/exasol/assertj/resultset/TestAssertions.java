package com.exasol.assertj.resultset;

import org.assertj.core.api.Condition;

public final class TestAssertions {
    private TestAssertions() {
    }

    public static <T> void assertThat(final T actual, final Condition<?> condition) {
        assertThat("", actual, condition);
    }

    public static void assertThat(final java.sql.ResultSet actual, final ResultSetStructureMatcher condition) {
        if (!condition.matches(actual)) {
            throw new AssertionError("\nExpected: " + condition.expectedDescription() + "\n     but: "
                    + condition.actualDescription());
        }
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static <T> void assertThat(final String reason, final T actual, final Condition<?> condition) {
        if (!((Condition) condition).matches(actual)) {
            if (condition instanceof FuzzyCellMatcher<?> fuzzyCellMatcher) {
                throw new AssertionError(reason + "\nExpected: " + condition + "\n     but:"
                        + fuzzyCellMatcher.mismatchDescription(actual));
            }
            throw new AssertionError(reason + "\nExpected: " + condition + "\n     but: " + actual);
        }
    }

    public static void assertThat(final String reason, final boolean assertion) {
        if (!assertion)
            throw new AssertionError(reason);
    }
}
