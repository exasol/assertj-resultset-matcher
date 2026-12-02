# Architecture Constraints

## Technical Constraints

### Java 17 Library Requirement
`constr~java-17-library-requirement~1`

The published library uses Java 17 bytecode and Java 17 APIs.

Needs: dsn

### Java 17 Build
`dsn~java-17-build~4`

The Maven compiler and Javadoc plugins use release 17 while the primary build runs on Java 21.

Covers:
- `constr~java-17-library-requirement~1`

Needs: bld
