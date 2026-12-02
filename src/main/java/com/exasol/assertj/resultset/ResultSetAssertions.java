package com.exasol.assertj.resultset;

import java.sql.ResultSet;

/**
 * Entry point for AssertJ assertions on JDBC result sets.
 */
public final class ResultSetAssertions {
    private ResultSetAssertions() {
        // utility class
    }

    /**
     * Create an AssertJ assertion for a JDBC result set.
     *
     * @param actual result set under test
     * @return a custom result-set assertion
     */
    public static ResultSetAssert assertThat(final ResultSet actual) {
        return new ResultSetAssert(actual);
    }
}
