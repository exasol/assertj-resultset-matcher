# Developer Guide

## Building with Java 21 and Java 17 artifacts

The build uses Java 21 as its primary JDK. Maven selects that JDK through the `java.version` property in `pom.xml` and the Maven Toolchains configuration.

Run the complete build, including integration tests, with:

```shell
mvn clean verify
```

The published library requires Java 17. The Maven Compiler and Javadoc plugins use `--release 17` (`<release>17</release>`), which emits Java 17 bytecode and limits the available Java APIs to the Java 17 API surface.

Consequently, production code must not use Java language features or JDK APIs introduced after Java 17.

The `test` goal runs Maven Surefire only; use `verify` on Java 21 to include the Maven Failsafe integration tests. The compiler and Javadoc plugins use release 17, so the published library remains compatible with Java 17.
