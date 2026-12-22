package com.exasol.assertj.resultset;

import static com.exasol.assertj.resultset.TestAssertions.assertThat;
import static com.exasol.assertj.resultset.TestConditions.endsWith;
import static com.exasol.assertj.resultset.TestConditions.equalTo;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.*;

/**
 * This integration test runs cell content matching tests against the Apache Derby database.
 */
class CellValueMatcherIT extends AbstractCellValueMatcherTest {
    @BeforeEach
    void beforeEach() throws SQLException {
        final Connection connection = connectToDerby();
        this.statement = connection.createStatement();
    }

    @AfterEach
    void afterEach() {
        execute("DROP TABLE T");
    }

    @Override
    protected String getTestTableName() {
        return "T";
    }

    // [itest->dsn~match-strict-cell-types~1]
    @Test
    void testMatchIntegerToJavaInteger() {
        assertTypeStrictMatch("INTEGER", "1001", 1001);
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testFuzzyUpcastOnlyMismatch() {
        final AssertionError error = assertTypeFuzzyMismatch("INTEGER", "12",
                UpcastOnlyCellMatcher.isOnlyUpcastTo((short) 12));
        assertThat(error.getMessage(), endsWith(
                "expected was type that can safely be cast to java.lang.Short but was <12>"));
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testFuzzyUpcastOnlyMismatchToFloat() {
        final AssertionError error = assertTypeFuzzyMismatch("INTEGER", "12",
                UpcastOnlyCellMatcher.isOnlyUpcastTo(12.0f));
        assertThat(error.getMessage(), endsWith(
                "expected was type that can safely be cast to java.lang.Float but was <12>"));
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testFuzzyUpcastOnlyMatchToDouble() {
        assertTypeFuzzyMatch("INTEGER", "12", UpcastOnlyCellMatcher.isOnlyUpcastTo(12.0d));
    }

    // [itest->dsn~match-values-without-java-type-checks~1]
    @Test
    void testFuzzyMatchVarcharToInt() {
        assertTypeFuzzyMatch("VARCHAR(5)", "'12'", FuzzyCellMatcher.fuzzilyEqualTo(12));
    }

    // [itest->dsn~match-values-without-java-type-checks~1]
    @Test
    void testFuzzyMatchIntegerToVarchar() {
        assertTypeFuzzyMatch("INTEGER", "12", FuzzyCellMatcher.fuzzilyEqualTo("12"));
    }

    // [itest->dsn~match-values-without-java-type-checks~1]
    @Test
    void testFuzzyMismatchVarcharToInt() {
        final AssertionError assertionError = assertTypeFuzzyMismatch("VARCHAR(5)", "'test'",
                FuzzyCellMatcher.fuzzilyEqualTo(12));
        assertThat(assertionError.getMessage(), equalTo("\nExpected: ResultSet with <1> rows and <1> columns\n     "
                + "but: ResultSet with <1> rows and <1> columns where content deviates starting row <1>, column <1>: "
                + "expected was a value equal to <12> but was <test>"));
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testFuzzyUpcastOnlyMatchToInteger() {
        assertTypeFuzzyMatch("INTEGER", "12", UpcastOnlyCellMatcher.isOnlyUpcastTo(12));
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testFuzzyUpcastOnlyMatchToLong() {
        assertTypeFuzzyMatch("INTEGER", "12", UpcastOnlyCellMatcher.isOnlyUpcastTo(12L));
    }

    // [itest->dsn~match-values-without-java-type-checks~1]
    @Test
    void testFuzzyMatchNullValue() {
        assertTypeFuzzyMatch("VARCHAR(10)", null, FuzzyCellMatcher.fuzzilyEqualTo(null));
    }

}
