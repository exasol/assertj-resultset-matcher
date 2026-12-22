package com.exasol.assertj.resultset;

import java.sql.ResultSet;

import org.assertj.core.api.AbstractAssert;

/**
 * AssertJ assertion for JDBC result sets.
 */
public final class ResultSetAssert extends AbstractAssert<ResultSetAssert, ResultSet> {
    ResultSetAssert(final ResultSet actual) {
        super(actual, ResultSetAssert.class);
    }

    /**
     * Assert that this result set has the same structure and values as {@code expected}.
     *
     * @param expected expected result set
     * @return this assertion for fluent use
     */
    // [impl->dsn~compare-equal-result-sets~2]
    public ResultSetAssert matches(final ResultSet expected) {
        isNotNull();
        final ResultSetMatcher matcher = ResultSetMatcher.matchesResultSet(expected);
        if (!matcher.matches(this.actual)) {
            failWithMessage("Expected result set to match <%s> but was <%s>", matcher.expectedDescription(),
                    matcher.actualDescription());
        }
        return this;
    }

    /**
     * Assert that this result set matches an expected-table definition.
     *
     * @param expected expected-table builder
     * @return this assertion for fluent use
     */
    // [impl->dsn~build-and-match-ordered-rows~1]
    public ResultSetAssert matches(final ResultSetStructureMatcher.Builder expected) {
        return matches(expected.matches());
    }

    /**
     * Assert that this result set matches an expected table in any row order.
     *
     * @param expected expected-table builder
     * @return this assertion for fluent use
     */
    // [impl->dsn~match-unordered-rows-exactly-once~1]
    public ResultSetAssert matchesInAnyOrder(final ResultSetStructureMatcher.Builder expected) {
        return matches(expected.matchesInAnyOrder());
    }

    private ResultSetAssert matches(final ResultSetStructureMatcher matcher) {
        isNotNull();
        if (!matcher.matches(this.actual)) {
            failWithMessage("Expected result set to match <%s> but was <%s>", matcher.expectedDescription(),
                    matcher.actualDescription());
        }
        return this;
    }
}
