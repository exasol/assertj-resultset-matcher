package com.exasol.assertj.resultset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class AbstractResultSetMatcherTest {
    protected Statement statement;

    protected Connection connectToDerby() throws SQLException {
        try {
            Class.forName("org.apache.derby.iapi.jdbc.AutoloadedDriver");
        } catch (final ClassNotFoundException exception) {
            throw new IllegalStateException("Apache Derby test driver is unavailable", exception);
        }
        return DriverManager.getConnection("jdbc:derby:memory:test;create=true");
    }

    protected void execute(final String sql) {
        try {
            this.statement.execute(sql);
        } catch (final SQLException exception) {
            throw new AssertionError("Unable to execute SQL statement: " + sql, exception);
        }
    }

    protected ResultSet query(final String sql) {
        try {
            return this.statement.executeQuery(sql);
        } catch (final SQLException exception) {
            throw new AssertionError("Unable to run query: " + sql, exception);
        }
    }
}
