# AssertJ Resultset Matcher 1.0.0, released 2026-12-22

Code name: Streamlined API

## Summary

This release streamlines the API and migrates the tests from Hamcrest to AssertJ. The API changes are breaking for users of version 0.1.0.

## Breaking API Changes

* Removed `ResultSetAssertions.assertThat()` and `ResultSetAssert`. Use AssertJ's `assertThat(resultSet).is(condition)` with the conditions below instead of the custom `matches()` and `matchesInAnyOrder()` assertion methods.
* Renamed `ResultSetMatcher.matchesResultSet(expected)` to `equalToResultSet(expected)`. The matcher is now an AssertJ `Condition<ResultSet>`, so compare result sets with `assertThat(actual).is(equalToResultSet(expected))`.
* The expected-table builder returned by `table(...)` is now an AssertJ condition and can be passed directly to `is()`. Remove the builder's former `matches()` call; strict type matching remains the default.
* Replace the builder's `matchesInAnyOrder()` with `inAnyOrder()`. Replace the type-mode arguments to `matches(mode)` and `matchesInAnyOrder(mode)` with `withTypeMatchMode(mode)`, combining it with `inAnyOrder()` when needed.

For example, an unordered comparison with a selected type match mode is now written as:

```java
assertThat(actual).is(table("INTEGER")
        .row(1)
        .withTypeMatchMode(mode)
        .inAnyOrder());
```
