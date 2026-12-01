# Solution Strategy

## Main Technical Approach

The library will implement `ResultSetAssert`, an AssertJ `AbstractAssert` specialization created by `ResultSetAssertions.assertThat(ResultSet)`. `ResultSetAssert` compares two result sets directly or evaluates a `ResultSetStructureMatcher` expected-table definition. Existing matching algorithms are extracted into internal helpers so assertion failures can use AssertJ diagnostics.

## Key Quality Drivers

Diagnostic mismatch descriptions, Java 11 compatibility, and integration-test usability shape the implementation.

## Reuse of Existing Facilities

The implementation uses JDBC metadata and getters, AssertJ custom assertions and `Condition` composition, JUnit 5 tests, and Maven packaging.

## Data and Control Flow Strategy

Each matcher reads a forward-only result set once. The table matcher first validates metadata, then evaluates rows in configured order or against all expected rows for unordered matching.
