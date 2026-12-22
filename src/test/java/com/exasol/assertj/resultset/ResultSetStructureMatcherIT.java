package com.exasol.assertj.resultset;

import static com.exasol.assertj.resultset.ResultSetStructureMatcher.table;
import static org.assertj.core.api.Assertions.assertThat;
import org.assertj.core.api.Condition;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.exasol.assertj.resultset.ResultSetStructureMatcher.Builder;

// Derby does not support SELECT FROM VALUES, so we have to create actual tables and insert values into them in the
// test preparation. Don't try to rewrite this with SELECT FROM VALUES.

class ResultSetStructureMatcherIT extends AbstractResultSetMatcherTest {
    @BeforeEach
    void beforeEach() throws SQLException {
        final Connection connection = connectToDerby();
        this.statement = connection.createStatement();
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    // [itest->dsn~match-strict-cell-types~1]
    @Test
    void testMatchSimpleResultSet() {
        execute("CREATE TABLE SIMPLE(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO SIMPLE VALUES ('foo', 1), ('bar', 2)");
        assertThat(query("SELECT * FROM SIMPLE")).is(table().row("foo", 1).row("bar", 2));
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectTooManyRows() {
        execute("CREATE TABLE TO_MANY_ROWS(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO TO_MANY_ROWS VALUES ('foo', 1), ('bar', 2)");
        assertQueryResultNotMatched("SELECT * FROM TO_MANY_ROWS", table().row("foo", 1),
                "ResultSet with <1> rows and <2> columns", "ResultSet with <2> rows and <2> columns");
    }

    private void assertQueryResultNotMatched(final String sql, final ResultSetStructureMatcher.Builder matcher,
            final String expectedMessage, final String actualMessage) {
        final ResultSet resultSet = query(sql);
        assertFalse(matcher.matches(resultSet));
        assertThat(matcher.expectedDescription()).as("expectation message").isEqualTo(expectedMessage);
        assertThat(matcher.actualDescription()).as("mismatch message").isEqualTo(actualMessage);
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectTooFewRows() {
        execute("CREATE TABLE TO_FEW_ROWS(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO TO_FEW_ROWS VALUES ('foo', 1), ('bar', 2)");
        assertQueryResultNotMatched("SELECT * FROM TO_FEW_ROWS",
                table().row("foo", 1).row("bar", 2).row("baz", 3), "ResultSet with <3> rows and <2> columns",
                "ResultSet with <2> rows and <2> columns");
    }

    // [itest->dsn~match-strict-cell-types~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectCellValueMismatch() {
        execute("CREATE TABLE CELL_VALUE_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO CELL_VALUE_MISMATCH VALUES ('foo', 1), ('error_here', 2)");
        assertQueryResultNotMatched("SELECT * FROM CELL_VALUE_MISMATCH", table().row("foo", 1).row("bar", 2),
                "ResultSet with <2> rows and <2> columns", "ResultSet with <2> rows and <2> columns" //
                        + " where content deviates starting row <2>, column <1>: expected was value with exact Java type but was <error_here>");
    }

    // [itest->dsn~match-strict-cell-types~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectCellTypeMismatch() {
        execute("CREATE TABLE CELL_TYPE_MISMATCH(COL1 VARCHAR(20), COL2 DECIMAL(2,0))");
        execute("INSERT INTO CELL_TYPE_MISMATCH VALUES ('foo', 1), ('bar', 2)");
        assertQueryResultNotMatched("SELECT * FROM CELL_TYPE_MISMATCH", table().row("foo", 1).row("bar", 2),
                "ResultSet with <2> rows and <2> columns", "ResultSet with <2> rows and <2> columns" //
                        + " where content deviates starting row <1>, column <2>: " //
                        + "expected was value with exact Java type but was <1>");
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    @Test
    void testDetectColumnCountMismatchDuringRowDefinition() {
        final Builder table = table().row("foo");
        final AssertionError error = assertThrows(AssertionError.class, () -> table.row("bar", 1));
        assertThat(error.getMessage()).isEqualTo("Error constructing expected row 2. Expected 1 columns, but got 2.");
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectColumnCountMismatch() {
        execute("CREATE TABLE COLUMN_COUNT_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER, COL3 BOOLEAN)");
        execute("INSERT INTO COLUMN_COUNT_MISMATCH VALUES ('foo', 1, true), ('bar', 2, false)");
        assertQueryResultNotMatched("SELECT * FROM COLUMN_COUNT_MISMATCH",
                table().row("foo", 1).row("bar", 2), "ResultSet with <2> rows and <2> columns",
                "ResultSet with <2> rows and <3> columns");
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    // [itest->dsn~match-strict-cell-types~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectColumnTypeMismatch() {
        execute("CREATE TABLE COLUMN_TYPE_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER, COL3 BOOLEAN)");
        execute("INSERT INTO COLUMN_TYPE_MISMATCH VALUES ('foo', 1, true), ('bar', 2, false)");
        assertQueryResultNotMatched("SELECT * FROM COLUMN_TYPE_MISMATCH",
                table("VARCHAR", "INTEGER", "DATE").row("foo", 1, true).row("bar", 2, false),
                "ResultSet with <2> rows and <3> columns (VARCHAR, INTEGER, DATE)",
                "ResultSet with <2> rows and <3> columns (VARCHAR, INTEGER, BOOLEAN)");
    }

    // [itest->dsn~delegate-nested-cell-matching~2]
    @Test
    void testNestedDateMatcher() {
        assertThat(query("VALUES VARCHAR(CURRENT_DATE)")).is(
                table().row(new Condition<String>(value -> value.matches("\\d{4}-\\d{2}-\\d{2}"), "date")));
    }

    // [itest->dsn~delegate-nested-cell-matching~2]
    @Test
    void testNestedAnythingMatcher() {
        assertThat(query("VALUES VARCHAR(CURRENT_DATE)")).is(table().row(new Condition<>(value -> true, "anything")));
    }

    // [itest->dsn~match-safe-numeric-upcasts~1]
    @Test
    void testDetectCellValueFuzzyMismatch() {
        execute("CREATE TABLE CELL_VALUE_FUZZY_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO CELL_VALUE_FUZZY_MISMATCH VALUES ('foo', 1), ('error_here', 2)");
        assertQueryResultNotMatched("SELECT * FROM CELL_VALUE_FUZZY_MISMATCH",
                table().row("foo", 1).row("bar", 2).withTypeMatchMode(TypeMatchMode.UPCAST_ONLY),
                "ResultSet with <2> rows and <2> columns", //
                "ResultSet with <2> rows and <2> columns" //
                        + " where content deviates starting row <2>, column <1>: expected was safely upcastable value but was <error_here>");
    }

    // [itest->dsn~build-and-match-ordered-rows~1]
    @Test
    void testResultSetMatcherWithNoColumns() {
        execute("CREATE TABLE SIMPLE_TABLE_ONE_COLUMN(COL1 VARCHAR(20))");
        final ResultSet expected = query("SELECT * FROM SIMPLE_TABLE_ONE_COLUMN");
        assertFalse(table().matches(expected));
    }

    // [itest->dsn~match-strict-cell-types~1]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDetectFloatingPointMismatch() {
        execute("CREATE TABLE FLOAT_MISMATCH(COL1 FLOAT)");
        execute("INSERT INTO FLOAT_MISMATCH VALUES (3.141592653589)");
        assertQueryResultNotMatched("SELECT * FROM FLOAT_MISMATCH", table().row(3.1415926535899),
                "ResultSet with <1> rows and <1> columns", //
                "ResultSet with <1> rows and <1> columns where content deviates starting row <1>, column <1>: " //
                        + "expected was value with exact Java type but was <3.141592653589>");
    }

    // [itest->dsn~match-strict-cell-types~1]
    @Test
    void testMatchWithDefaultTolerance() {
        execute("CREATE TABLE SIMPLE_FLOATS_WITH_DEFAULT_TOLERANCE(COL1 FLOAT)");
        execute("INSERT INTO SIMPLE_FLOATS_WITH_DEFAULT_TOLERANCE VALUES (2.71), (3.14)");
        assertThat(query("SELECT * FROM SIMPLE_FLOATS_WITH_DEFAULT_TOLERANCE")).is(table().row(2.71).row(3.14));
    }

    // [itest->dsn~match-cells-with-numeric-tolerance~1]
    @Test
    void testMatchWithToleranceValue() {
        execute("CREATE TABLE SIMPLE_FLOATS_WITH_TOLERANCE(COL1 FLOAT)");
        execute("INSERT INTO SIMPLE_FLOATS_WITH_TOLERANCE VALUES (26.81), (26.83)");
        assertThat(query("SELECT * FROM SIMPLE_FLOATS_WITH_TOLERANCE")).is(table() //
                .withDefaultNumberTolerance(BigDecimal.valueOf(0.015)) //
                .row(26.82) //
                .row(26.82) //
        );
    }

    // [itest->dsn~match-cells-with-numeric-tolerance~1]
    @Test
    void testMatchWithToleranceUsingCellMatcher() {
        execute("CREATE TABLE SIMPLE_FLOATS_CELL_MATCHER(COL1 FLOAT)");
        execute("INSERT INTO SIMPLE_FLOATS_CELL_MATCHER VALUES (1.34), (2.567998)");
        final BigDecimal eps = BigDecimal.valueOf(0.015);
        assertThat(query("SELECT * FROM SIMPLE_FLOATS_CELL_MATCHER")).is(table() //
                .row(CellMatcherFactory.cellMatcher(1.35, TypeMatchMode.STRICT, eps)) //
                .row(CellMatcherFactory.cellMatcher(2.567997, TypeMatchMode.STRICT, eps)) //
        );
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    @Test
    void testMatchInAnyOrder() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER VALUES ('first', 1), ('second', 2), ('third', 3)");
        assertThat(query("SELECT * FROM IN_ANY_ORDER_MATCHER")).is(table() //
                .row("second", 2) //
                .row("third", 3) //
                .row("first", 1).inAnyOrder());
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    // [itest->dsn~delegate-nested-cell-matching~2]
    @Test
    void testMatchInAnyOrderWithNestedMatcher() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_NESTED(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_NESTED VALUES ('first', 1), ('second', 2), ('third', 3)");
        assertThat(query("SELECT * FROM IN_ANY_ORDER_MATCHER_NESTED")).is(table() //
                .row(new Condition<String>(value -> value.contains("con"), "contains con"), 2) //
                .row("third", new Condition<Integer>(value -> value > 2, "greater than 2")) //
                .row("first", 1).inAnyOrder());
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    @Test
    void testMatchInAnyOrderFailsBecauseTooManyRows() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_TOO_MANY_ROWS(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_TOO_MANY_ROWS VALUES ('first', 1), ('second', 2), ('third', 3)");
        assertQueryResultNotMatched("SELECT * FROM IN_ANY_ORDER_MATCHER_TOO_MANY_ROWS", //
                table().row("second", 2).row("third", 3).inAnyOrder(), //
                "ResultSet with <2> rows and <2> columns", //
                "ResultSet with <3> rows and <2> columns"
                        + " where row <1> was the first that did not match any expected row");
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    @Test
    void testMatchInAnyOrderFailsBecauseTooFewRows() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_TOO_FEW_ROWS(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_TOO_FEW_ROWS VALUES ('first', 1), ('second', 2)");
        assertQueryResultNotMatched("SELECT * FROM IN_ANY_ORDER_MATCHER_TOO_FEW_ROWS", //
                table().row("second", 2).row("third", 3).row("first", 1).inAnyOrder(),
                "ResultSet with <3> rows and <2> columns", //
                "ResultSet with <2> rows and <2> columns");
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    @Test
    void testMatchInAnyOrderFailsBecauseOfUnmatchedRow() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_UNMATCHED_ROW(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_UNMATCHED_ROW VALUES ('Moe', 1), ('Larry', 2), ('Curly', 3)");
        assertQueryResultNotMatched("SELECT * FROM IN_ANY_ORDER_MATCHER_UNMATCHED_ROW", //
                table().row("Larry", 2).row("Curly", 777).row("Moe", 1).inAnyOrder(),
                "ResultSet with <3> rows and <2> columns", //
                "ResultSet with <3> rows and <2> columns"
                        + " where row <3> was the first that did not match any expected row");
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    // [itest->dsn~delegate-nested-cell-matching~2]
    @Test
    void testMatchInAnyOrderFailsBecauseOfAmbiguousMatch() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_AMBIGUOUS(COL1 VARCHAR(10))");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_AMBIGUOUS VALUES ('Tic'), ('Tac'), ('Toe')");
        assertQueryResultNotMatched("SELECT * FROM IN_ANY_ORDER_MATCHER_AMBIGUOUS", //
                table().row("Toe").row("Tac").row(new Condition<String>(value -> value.matches("T.c"), "matches T.c")).inAnyOrder(),
                "ResultSet with <3> rows and <1> columns", //
                "ResultSet with <3> rows and <1> columns"
                        + " where at least one expected row matched multiple result rows."
                        + " Please narrow down the matching criteria to avoid ambiguity.");
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    // [itest->dsn~match-strict-cell-types~1]
    @Test
    void testMatchInAnyOrderFailsBecauseOfTypeMismatch() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_TYPE_MISMATCH(COL1 VARCHAR(10))");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_TYPE_MISMATCH VALUES ('Tic'), ('Tac'), ('Toe')");
        assertQueryResultNotMatched("SELECT * FROM IN_ANY_ORDER_MATCHER_TYPE_MISMATCH", //
                table("CHAR(10)").row("Toe").row("Tac").row(new Condition<String>(value -> value.matches("Tic"), "matches Tic")).inAnyOrder(),
                "ResultSet with <3> rows and <1> columns (CHAR(10))", //
                "ResultSet with <3> rows and <1> columns (VARCHAR)");
    }

    // [itest->dsn~match-unordered-rows-exactly-once~1]
    // [itest->dsn~match-values-without-java-type-checks~1]
    @Test
    void testMatchInAnyOrderWithNestedMatcherWithTypeCheckMode() {
        execute("CREATE TABLE IN_ANY_ORDER_MATCHER_WITH_TYPE_CHECK_MODE(COL1 VARCHAR(10), COL2 INTEGER)");
        execute("INSERT INTO IN_ANY_ORDER_MATCHER_WITH_TYPE_CHECK_MODE VALUES ('first', 1), ('second', 2), ('third', 3)");
        assertThat(query("SELECT * FROM IN_ANY_ORDER_MATCHER_WITH_TYPE_CHECK_MODE order by col2")).is(table() //
                .row("second", (long) 2) //
                .row("third", (byte) 3) //
                .row("first", 1).inAnyOrder().withTypeMatchMode(TypeMatchMode.NO_JAVA_TYPE_CHECK));
    }
}
