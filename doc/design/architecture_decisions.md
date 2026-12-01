# Architecture Decisions

## AssertJ Custom Assertion Integration

`ResultSetAssertions.assertThat(ResultSet)` will create a `ResultSetAssert` custom assertion extending AssertJ's `AbstractAssert`. The assertion API will expose result-set comparison and expected-table operations fluently, preserve the current diagnostic details, and report mismatches through AssertJ assertion failures. The existing matcher classes become internal comparison helpers rather than public Hamcrest matchers.

## Forward-Only Result Sets

Matchers consume result sets as they iterate. They collect only the state required to describe a mismatch and do not rewind result sets.
