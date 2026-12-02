package com.exasol.assertj.resultset;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UpcastOnlyCellMatcherTest {
    // [utest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testNullMatch() {
        final Integer nullValue = null;
        assertThat(nullValue).is(UpcastOnlyCellMatcher.isOnlyUpcastTo(nullValue));
    }

    // [utest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testUpcastMatch() {
        final Short actual = 500;
        final Long expected = 500L;
        assertThat(actual).is(UpcastOnlyCellMatcher.isOnlyUpcastTo(expected));
    }

    // [utest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testDowncastMismatch() {
        final Long actual = 500L;
        final Short expected = 500;
        assertThat(UpcastOnlyCellMatcher.isOnlyUpcastTo(expected).matches(actual)).isFalse();
    }
}
