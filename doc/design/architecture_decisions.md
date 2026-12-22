# Architecture Decisions

## AssertJ Custom Assertion Integration

`ResultSetAssertions.assertThat(ResultSet)` creates a `ResultSetAssert` custom assertion extending AssertJ's `AbstractAssert`. The assertion API exposes result-set comparison and expected-table operations fluently, preserves diagnostic details, and reports mismatches through AssertJ assertion failures. Comparison helpers evaluate expected-table definitions; they do not form the assertion entry point.

## Forward-Only Result Sets

Comparison helpers consume result sets as they iterate. They collect only the state required to describe a mismatch and do not rewind result sets.

## Which Derby Version Should the Integration Tests Run Against?
`dsn~select-derby-version-for-integration-tests~1`

Status: approved

The primary build runs on Java 21 and uses Apache Derby 10.17.1.0 for integration tests. Production artifacts target Java 17.

Rationale: Derby 10.17.1.0 requires Java 19 or later and is the current secure Derby version available to this project. Java 21 provides a supported runtime for that dependency while compiler and Javadoc release settings preserve the Java 17 library baseline.

Alternatives considered and rejected:

* Run Derby 10.17.1.0 on Java 17 — rejected because its class-file version requires Java 19 or later.
* Use Derby 10.16.1.1 on Java 17 — rejected because it has CVE-2022-46337 and fails the security gate.
* Replace Derby with another Java 17-compatible database — rejected because it expands this migration beyond the dependency and build decision.

Needs: bld
