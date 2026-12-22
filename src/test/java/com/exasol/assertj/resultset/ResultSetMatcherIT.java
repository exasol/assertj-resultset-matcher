package com.exasol.assertj.resultset;

import static com.exasol.assertj.resultset.ResultSetMatcher.equalToResultSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.assertj.core.api.ObjectAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opentest4j.MultipleFailuresError;

class ResultSetMatcherIT extends AbstractResultSetMatcherTest {
    private Connection connection;

    @BeforeEach
    void beforeEach() throws SQLException {
        this.connection = connectToDerby();
        this.statement = this.connection.createStatement();
    }

    // [itest->dsn~compare-equal-result-sets~2]
    @Test
    void testMatchResultSet() throws SQLException {
        execute("CREATE TABLE SIMPLE_TABLE(COL1 VARCHAR(20), COL2 INTEGER, COL3 BOOLEAN, COL4 TIMESTAMP)");
        execute("INSERT INTO SIMPLE_TABLE VALUES " //
                + "('foo', 1, true, '2020-01-01 23:03:20'), " //
                + "('bar', 2, false, '1960-01-01 23:03:20')");
        final ResultSet expected = query("SELECT * FROM SIMPLE_TABLE");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM SIMPLE_TABLE");
        assertThat(actual).is(equalToResultSet(expected));
    }

    @Test
    void testConditionReportsMismatchThroughAssertJ() throws SQLException {
        execute("CREATE TABLE EXPECTED_COLUMNS(A INTEGER, B INTEGER)");
        execute("CREATE TABLE ACTUAL_COLUMNS(A INTEGER)");
        final ResultSet expected = query("SELECT * FROM EXPECTED_COLUMNS");
        final Statement otherStatement = this.connection.createStatement();
        final ResultSet actual = otherStatement.executeQuery("SELECT * FROM ACTUAL_COLUMNS");
        final ResultSetMatcher matcher = equalToResultSet(expected);
        final ObjectAssert<ResultSet> objectAssert = assertThat(actual);
        final AssertionError error = assertThrows(AssertionError.class, () -> objectAssert.is(matcher));
        assertThat(error.getMessage()).contains("ResultSet with <2> column(s)", "ResultSet with <1> column(s)");
    }

    // [itest->dsn~compare-equal-result-sets~2]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testColumnsCounterMismatch() throws SQLException {
        execute("CREATE TABLE COL_COUNT_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO COL_COUNT_MISMATCH VALUES ('foo', 1), ('bar', 2)");
        execute("CREATE TABLE COL_COUNT_MISMATCH_2(COL1 VARCHAR(20))");
        execute("INSERT INTO COL_COUNT_MISMATCH_2 VALUES ('foo'), ('bar')");
        final ResultSet expected = query("SELECT * FROM COL_COUNT_MISMATCH");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM COL_COUNT_MISMATCH_2");
        assertMismatch(actual, expected, "ResultSet with <2> column(s)", "ResultSet with <1> column(s)");
    }

    private void assertMismatch(final ResultSet actual, final ResultSet expected, final String expectedDescription,
            final String expectedMismatchDescription) throws MultipleFailuresError {
        final ResultSetMatcher matcher = equalToResultSet(expected);
        assertAll(() -> assertThat(matcher.matches(actual)).as("expected mismatch").isFalse(), //
                () -> assertDescribeTo(matcher, expectedDescription), //
                () -> assertDescribeMismatch(matcher, expectedMismatchDescription));
    }

    private void assertDescribeTo(final ResultSetMatcher matcher, final String expectedDescription) {
        assertThat(matcher.expectedDescription()).isEqualTo(expectedDescription);
    }

    private void assertDescribeMismatch(final ResultSetMatcher matcher,
                                        final String expectedDescription) {
        assertThat(matcher.actualDescription()).isEqualTo(expectedDescription);
    }

    // [itest->dsn~compare-equal-result-sets~2]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testRowCounterMismatch() throws SQLException {
        execute("CREATE TABLE ROW_COUNT_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO ROW_COUNT_MISMATCH VALUES ('foo', 1), ('bar', 2)");
        execute("CREATE TABLE ROW_COUNT_MISMATCH_2(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO ROW_COUNT_MISMATCH_2 VALUES ('foo', 1)");
        final ResultSet expected = query("SELECT * FROM ROW_COUNT_MISMATCH");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM ROW_COUNT_MISMATCH_2");
        assertMismatch(actual, expected, "ResultSet with <2> row(s)", "ResultSet with <1> row(s)");
    }

    // [itest->dsn~compare-equal-result-sets~2]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testRowCounterMismatch2() throws SQLException {
        execute("CREATE TABLE ROW_COUNT_MORE_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO ROW_COUNT_MORE_MISMATCH VALUES ('foo', 1)");
        execute("CREATE TABLE ROW_COUNT_MORE_MISMATCH_2(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO ROW_COUNT_MORE_MISMATCH_2 VALUES ('foo', 1), ('bar', 2)");
        final ResultSet expected = query("SELECT * FROM ROW_COUNT_MORE_MISMATCH");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM ROW_COUNT_MORE_MISMATCH_2");
        assertMismatch(actual, expected, "ResultSet with <1> row(s)", "ResultSet with <2> row(s)");
    }

    // [itest->dsn~compare-equal-result-sets~2]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testValueMismatch() throws SQLException {
        execute("CREATE TABLE VALUE_MISMATCH(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO VALUE_MISMATCH VALUES ('foo', 1), ('bar', 2)");
        execute("CREATE TABLE VALUE_MISMATCH_2(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO VALUE_MISMATCH_2 VALUES ('foo', 1), ('bar', 100)");
        final ResultSet expected = query("SELECT * FROM VALUE_MISMATCH");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM VALUE_MISMATCH_2");
        assertMismatch(actual, expected, "Integer field value <2> (column 2, row 2)",
                "Integer field value <100> (column 2, row 2)");
    }

    // [itest->dsn~compare-equal-result-sets~2]
    // [itest->dsn~describe-ordered-deviation~2]
    @Test
    void testDataTypeMismatch() throws SQLException {
        execute("CREATE TABLE DATA_TYPE_MISMATCH(COL1 VARCHAR(20), COL2 VARCHAR(20))");
        execute("INSERT INTO DATA_TYPE_MISMATCH VALUES ('foo', '1'), ('bar', '2')");
        execute("CREATE TABLE DATA_TYPE_MISMATCH_2(COL1 VARCHAR(20), COL2 INTEGER)");
        execute("INSERT INTO DATA_TYPE_MISMATCH_2 VALUES ('foo', 1), ('bar', 2)");
        final ResultSet expected = query("SELECT * FROM DATA_TYPE_MISMATCH");
        // Derby doesn't support two opened result sets on one statement, so we create one more statement.
        final Statement statement2 = this.connection.createStatement();
        final ResultSet actual = statement2.executeQuery("SELECT * FROM DATA_TYPE_MISMATCH_2");
        assertMismatch(actual, expected, "Column <2> with JDBC Data Type 12", "Column <2> with JDBC Data Type 4");
    }
}
