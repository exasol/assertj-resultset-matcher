# Context and Scope

## System Boundary

The library contains AssertJ conditions for JDBC `ResultSet` objects.
JDBC drivers, test frameworks, databases, and the code under test are outside the library.

## Users and Neighboring Systems

* Java test authors use the public conditions through AssertJ assertions.
* JDBC drivers provide result-set metadata and values.
* Maven packages the library for test dependencies.

## External Interfaces

The assertion entry point is AssertJ’s `assertThat(resultSet).is(condition)`, with a result-set condition.
Expected tables are defined with `ResultSetStructureMatcher`; cell conditions and type matching are configured through `CellMatcherFactory`, `FuzzyCellMatcher`, `UpcastOnlyCellMatcher`, and `TypeMatchMode`.

## State and Persistence

The library keeps comparison state in memory. It has no persistent storage or network interface.

## Explicit Non-Goals

* The library does not execute SQL.
* The library does not manage database connections or result-set lifecycles.
