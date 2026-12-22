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
## Dependency Updates

### Compile Dependency Updates

* Added `org.assertj:assertj-core:3.27.7`

### Test Dependency Updates

* Added `com.exasol:bucketfs-java:6.0.0`
* Added `com.exasol:exasol-testcontainers:10.0.0`
* Added `commons-codec:commons-codec:1.23.0`
* Added `org.apache.derby:derby:10.17.1.0`
* Added `org.eclipse.yasson:yasson:3.0.7`
* Added `org.junit.jupiter:junit-jupiter-params:6.1.3`
* Added `org.slf4j:slf4j-jdk14:2.0.20`
* Added `org.testcontainers:testcontainers-junit-jupiter:2.0.5`

### Plugin Dependency Updates

* Added `com.diffplug.spotless:spotless-maven-plugin:3.12.0`
* Added `com.exasol:error-code-crawler-maven-plugin:2.1.3`
* Added `com.exasol:project-keeper-maven-plugin:5.9.0`
* Added `io.github.git-commit-id:git-commit-id-maven-plugin:10.0.2`
* Added `org.apache.maven.plugins:maven-artifact-plugin:3.7.0`
* Added `org.apache.maven.plugins:maven-clean-plugin:3.5.0`
* Added `org.apache.maven.plugins:maven-compiler-plugin:3.16.0`
* Added `org.apache.maven.plugins:maven-deploy-plugin:3.2.0`
* Added `org.apache.maven.plugins:maven-enforcer-plugin:3.7.0`
* Added `org.apache.maven.plugins:maven-failsafe-plugin:3.6.1`
* Added `org.apache.maven.plugins:maven-gpg-plugin:3.2.8`
* Added `org.apache.maven.plugins:maven-install-plugin:3.2.0`
* Added `org.apache.maven.plugins:maven-jar-plugin:3.5.1`
* Added `org.apache.maven.plugins:maven-javadoc-plugin:3.12.0`
* Added `org.apache.maven.plugins:maven-resources-plugin:3.5.0`
* Added `org.apache.maven.plugins:maven-site-plugin:3.22.0`
* Added `org.apache.maven.plugins:maven-source-plugin:3.4.0`
* Added `org.apache.maven.plugins:maven-surefire-plugin:3.6.1`
* Added `org.apache.maven.plugins:maven-toolchains-plugin:3.3.0`
* Added `org.basepom.maven:duplicate-finder-maven-plugin:2.0.1`
* Added `org.codehaus.mojo:build-helper-maven-plugin:3.9.0`
* Added `org.codehaus.mojo:flatten-maven-plugin:1.10.1`
* Added `org.codehaus.mojo:versions-maven-plugin:2.26.0`
* Added `org.jacoco:jacoco-maven-plugin:0.8.16`
* Added `org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382`
* Added `org.sonatype.central:central-publishing-maven-plugin:0.12.0`
* Added `org.sonatype.ossindex.maven:ossindex-maven-plugin:3.2.0`
* Added `org.spdx:spdx-maven-plugin:1.0.4`
