package com.exasol.assertj.resultset;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import org.assertj.core.api.Condition;
import static org.junit.jupiter.api.Assertions.*;

/**
 * This integration test runs row matching tests against the Apache Derby database.
 */
class RowMatcherIT extends AbstractResultSetMatcherTest {
    @BeforeEach
    void beforeEach() throws SQLException {
        final Connection connection = connectToDerby();
        this.statement = connection.createStatement();
    }

    @AfterEach
    void afterEach() {
        execute("DROP TABLE T");
    }

    // This is a regression test for https://github.com/exasol/hamcrest-resultset-matcher/issues/44
    // [itest->dsn~match-unordered-rows-exactly-once~1]
    @Test
    void testMatchingInAnyOrderAndExpectingThreeColumnsThrowsAssertionErrorWhenResultSetHasOnlyTwoColumns()
            throws SQLException {
        execute("CREATE TABLE T(I INTEGER, V VARCHAR(20))");
        execute("INSERT INTO T VALUES (1, 'a'), (2, 'b')");
        final ResultSetStructureMatcher.Builder anyOrderMatcher = ResultSetStructureMatcher //
                .table()//
                .row(1, "a", 1) //
                .row(new Condition<Integer>(value -> value > 0, "greater than 0"), "b", 3) //
                .inAnyOrder();
        try (final ResultSet result = query("SELECT * FROM T")) {
            final AssertionError error = assertThrows(AssertionError.class,
                    () -> anyOrderMatcher.matches(result));
            assertThat(error.getMessage()).startsWith("Row expectation definition 1 tries to validate the value of row 1, "
                    + "column 3 but that value can't be read from the result set. "
                    + "This usually means the column does not exist. \nCaused by SQL error:");
        }
    }

    // This is a regression test for https://github.com/exasol/hamcrest-resultset-matcher/issues/44
    // [itest->dsn~build-and-match-ordered-rows~1]
    @Test
    void testMatchingInStrictOrderAndExpectingThreeColumnsThrowsAssertionErrorWhenResultSetHasOnlyTwoColumns()
            throws SQLException {
        execute("CREATE TABLE T(I INTEGER, V VARCHAR(20))");
        execute("INSERT INTO T VALUES (1, 'A'), (2, 'B')");
        final ResultSetStructureMatcher.Builder orderedMatcher = ResultSetStructureMatcher //
                .table()//
                .row(1, "A", 1) //
                .row(new Condition<Integer>(value -> value > 0, "greater than 0"), "B", 3) //
        ;
        try (final ResultSet result = query("SELECT * FROM T")) {
            final AssertionError error = assertThrows(AssertionError.class, () -> orderedMatcher.matches(result));
            assertThat(error.getMessage()).startsWith("Row expectation definition 1 tries to validate the value of row 1, "
                    + "column 3 but that value can't be read from the result set. "
                    + "This usually means the column does not exist. \nCaused by SQL error:");

        }
    }
}
