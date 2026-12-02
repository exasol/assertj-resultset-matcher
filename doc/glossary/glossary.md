# Glossary

## JDBC Result Set

A `java.sql.ResultSet` returned by a JDBC query.

## Result-Set Assertion

An AssertJ custom assertion, created with `ResultSetAssertions.assertThat(ResultSet)`, that validates a JDBC result set.

## Expected Table

A table definition built with `ResultSetStructureMatcher.table()` and evaluated by a result-set assertion.

## Strict Matching

Value matching with exact Java-type equality.

## Fuzzy Matching

Value matching that converts compatible numeric values and supports numeric tolerances.

## Upcast-Only Matching

Value matching that accepts safe numeric widening and rejects unsafe narrowing.
