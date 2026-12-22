# Solution Strategy

## Main Technical Approach

The library provides AssertJ conditions evaluated by `assertThat(resultSet).is(condition)`.
Conditions compare two result sets or evaluate an expected-table definition and retain mismatch details for AssertJ failure messages.

## Key Quality Drivers

Diagnostic mismatch descriptions, Java 17 compatibility, and integration-test usability shape the implementation.

## Reuse of Existing Facilities

The implementation uses JDBC metadata and getters, AssertJ `Condition` composition, JUnit tests, and Maven packaging.

## Data and Control Flow Strategy

Each comparison helper reads a forward-only result set once. The expected-table matcher first validates metadata, then evaluates rows in configured order or against all expected rows for unordered matching.
