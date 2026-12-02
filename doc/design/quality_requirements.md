# Quality Requirements

## Code Quality

The Maven compiler enables lint warnings as errors and compiles production code for Java 17.

## Test Quality

JUnit integration tests run against Apache Derby and Exasol test containers. Unit tests cover cell-matcher behavior.

## Static Analysis and Security Gates

GitHub Actions runs Maven verification, Project Keeper checks, dependency checks, and Sonar analysis when credentials are available.

## Testability and Coverage

Assertion behavior is observable through AssertJ assertion failures and their diagnostic messages. The CI build runs the full verification build with Java 21 while production artifacts target Java 17.
