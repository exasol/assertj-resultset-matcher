# Building Block View

## Component Overview

```plantuml
@startuml
component "AssertJ assertion" as AssertJ
component "Result-set conditions" as Conditions
component "ResultSet comparison helpers" as Comparison
component "CellMatcherFactory" as Factory
database "JDBC ResultSet" as ResultSet
AssertJ --> Conditions
Conditions --> Comparison
Comparison --> Factory
Conditions --> ResultSet
Comparison --> ResultSet
@enduml
```

## Components

### Result-Set Assertion

The result-set condition compares metadata, rows, and supported JDBC cell types of two result sets through AssertJ assertions.

### Expected-Table Definition and Builder

`ResultSetStructureMatcher.Builder` records expected column descriptions, rows, ordering, calendar, tolerance, and type mode.
The builder evaluates that definition against one result set.

### Cell Matchers

`CellMatcherFactory` combines value matching with strict or upcast type matching. `FuzzyCellMatcher` handles comparable values and tolerances; `UpcastOnlyCellMatcher` validates numeric widening.
