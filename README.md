<div align="center">

# Kata 6 · SQLite Persistence

**Swap the storage, keep the domain.**<br>
A Java application that reads and filters the same game objects from SQLite, two delimited files, and memory through one shared database port.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-JDBC_3.53-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5.11-25A162?style=for-the-badge&logo=junit5&logoColor=white)

![Tests](https://img.shields.io/badge/tests-117_passing-brightgreen?style=flat-square)
![Architecture](https://img.shields.io/badge/architecture-ports_%26_adapters-blueviolet?style=flat-square)
[![Repetition](https://img.shields.io/badge/repetition-3_of_3-brightgreen?style=flat-square)](#repetition-history)

[Quick start](#build-and-run) · [Architecture](#architecture-and-design-decisions) · [Tests](#verification-and-tests) · [Limitations](#current-scope-and-limitations)

</div>

---

## Table of contents

| | Section | | Section |
| :-: | --- | :-: | --- |
| 1 | [Objective and third repetition](#objective-and-third-repetition) | 7 | [Project structure](#project-structure) |
| 2 | [Requirements and dependencies](#requirements-and-dependencies) | 8 | [Verification and tests](#verification-and-tests) |
| 3 | [Build and run](#build-and-run) | 9 | [Repetition history](#repetition-history) |
| 4 | [Included databases and output](#included-databases-and-output) | 10 | [Current scope and limitations](#current-scope-and-limitations) |
| 5 | [Architecture and design decisions](#architecture-and-design-decisions) | 11 | [Explanatory video](#explanatory-video) |
| 6 | [How the clients work](#how-the-clients-work) | | |

---

## Objective and third repetition

This third repetition implements a Java application that reads game objects from **SQLite**, from **two local file databases**, and from **memory**. Its objective is to replace the persistence mechanism while keeping the domain model and the application's reading contract stable.

`Main` reads the three databases through the `DatabaseClient` port, prints their object counts, and compares their contents. As the **variation of this repetition**, it loads the SQLite objects into an `InMemoryDatabase`, compares both reads, and runs a filtered query (collidable objects narrower than `32`) on SQLite and on memory. It then runs the repetition 2 query (enemies with a width of at least `30`) through `gameObjectsBy` on the three bundled clients and checks that they return the same objects. Finally, it demonstrates file insertion, filtered selection, deletion, reopening, and a missing-file error using temporary sample files. The same `GameObject` model represents an object regardless of its storage format.

The exercise focuses on:

- 🔌 **Connecting** to SQLite and executing a parameterized query
- 🗺️ **Mapping** rows into domain objects
- 🧱 **Separating** the persistence adapters from the domain behind a domain-shaped port
- 🛡️ **Handling** errors and closing resources

The port only exposes reading and filtering. Insert and delete operations remain available on each concrete adapter for code that explicitly chooses that adapter.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Requirements and dependencies

| Requirement or dependency | Version | Purpose |
| --- | :-: | --- |
| JDK | `21` | Compile and run the Java application |
| Apache Maven | `3.x` | Resolve dependencies, compile, and run tests |
| `org.xerial:sqlite-jdbc` | `3.53.4.0` | Connect to SQLite through JDBC |
| `org.junit.jupiter:junit-jupiter` | `5.11.4` | Run the automated tests |
| `maven-surefire-plugin` | `3.5.4` | Discover and execute the JUnit tests |

The driver, test library, and test plugin are declared in [`pom.xml`](pom.xml). Maven downloads the required dependencies and plugins on the first execution.

> [!NOTE]
> No external database server is needed. SQLite runs embedded, and the required data resources are included in the repository.

> [!IMPORTANT]
> Make sure `JAVA_HOME` points to a **JDK 21** installation and that `java` and `mvn` are available in the terminal.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Build and run

> [!TIP]
> Run every command from the repository root, where `pom.xml` is located. The paths used by `Main` are relative to that directory.

| Goal | Command |
| --- | --- |
| Compile from a clean build | `mvn clean compile` |
| Run the application | `mvn compile exec:java "-Dexec.mainClass=reivajh06.kata6.Main"` |
| Run all tests | `mvn test` |
| Clean build including tests | `mvn clean test` |

```shell
mvn compile exec:java "-Dexec.mainClass=reivajh06.kata6.Main"
```

The run command uses the Exec Maven plugin (`org.codehaus.mojo:exec-maven-plugin`) to start `Main` with the project dependencies on the classpath. The plugin is not declared in `pom.xml`; Maven resolves it from the `exec` prefix and downloads it on first use.

**IntelliJ IDEA:** open the repository as a Maven project, select JDK 21, and run `reivajh06.kata6.Main` with the repository root as the working directory.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Included databases and output

| Resource | Storage | Description |
| --- | --- | --- |
| 🗄️ [`game_objects.db`](src/main/resources/game_objects.db) | SQLite | Included database containing the `game_objects` table |
| 📜 [`game_objects.sql`](src/main/resources/game_objects.sql) | SQL script | Creates the schema and inserts the initial data |
| 📄 [`file_database.csv`](src/main/resources/file_database.csv) | Delimited file | Game objects separated by `;` |
| 📄 [`file_database.text`](src/main/resources/file_database.text) | Delimited file | Game objects separated by `:` |

### Record format

The SQLite table stores a numeric primary key plus `identifier`, `name`, `type`, `texture`, `width`, `height`, and `collidable`. The domain's `GameObject.id` maps to `identifier`; the internal numeric SQLite key is not part of the domain record.

Both file databases have **no header**, ignore empty lines, and use this field order:

```text
identifier;name;type;texture;width;height;collidable
```

For example, the CSV contains:

```text
enemy_slime;Green Slime;ENEMY;sprites/enemies/slime.png;32.0;32.0;true
```

| | SQLite | CSV | Text |
| --- | :-: | :-: | :-: |
| Separator | — | `;` | `:` |
| Booleans | `1` / `0` | `true` / `false` | `true` / `false` |

### Program output

Output recorded on **6 December 2026** from the current revision:

```text
SQLite: 139 game objects
CSV: 139 game objects
Text: 139 game objects
SQLite and CSV match: true
SQLite and text match: true
CSV and text match: true
Memory (loaded from SQLite): 139 game objects
SQLite and memory match: true
SQLite collidables narrower than 32: 1
Memory collidables narrower than 32: 1
SQLite and memory filtered results match: true
SQLite enemies with width >= 30: [enemy_slime, enemy_blue_slime, …, enemy_bandit_captain]
CSV enemies with width >= 30: [enemy_slime, enemy_blue_slime, …, enemy_bandit_captain]
Text enemies with width >= 30: [enemy_slime, enemy_blue_slime, …, enemy_bandit_captain]
Filtered results match: true
```

Each filtered line lists the same 25 identifiers; they are shortened here.

The comparison groups objects by their complete record value and counts occurrences. It ignores row order, compares every domain field, and detects duplicate occurrences as well as missing or different objects. `Main` reads the supplied resources without modifying them.

All three resources contain the same 139 records defined by `game_objects.sql`, so reading the same data through any adapter produces the same domain objects.

### In-memory client

The variation of this repetition adds `InMemoryDatabase`, an adapter that keeps its game objects in a list. It only implements `gameObjects()` and an empty `close()`; filtering comes from the port's default `gameObjectsBy`. `Main` fills it with the objects already read from SQLite:

```java
try(DatabaseClient memoryDatabase = new InMemoryDatabase(sqliteObjects)) {
    List<Condition> smallCollidables = List.of(
            Condition.ofValue(GameObjectField.COLLIDABLE, true),
            Condition.valueLessThan(GameObjectField.WIDTH, 32.0, false)
    );
    ...
}
```

The same conditions become `WHERE collidable = ? AND width < ?` in SQLite and an in-memory filter in `InMemoryDatabase`. Only one of the 139 objects matches, so the comparison shows both adapters excluding the same rows.

The client copies the list it receives, so later changes to the caller's list do not reach it, and every read returns a new copy. Null elements are **dropped on purpose** when the client is created: a list of 140 entries with one `null` produces a client with 139 objects.

### Filtered query across clients

Repetition 2 introduced this query, which builds one list of conditions and passes it to every file and SQLite client through the port:

```java
List<Condition> wideEnemies = List.of(
        Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY),
        Condition.valueGreaterThan(GameObjectField.WIDTH, 30.0, true)
);
```

`SqlDatabaseClient` translates it into `WHERE type = ? AND width >= ?`, while both `FileDatabaseClient`s filter in memory with the port's default method. `Main` prints the identifiers each client returns and compares the three results with the same order-independent comparison used for the full reads.

### File operation samples

The next part demonstrates the same operations with `;` and `:` delimiters. Each demonstration starts with an empty temporary file, inserts three sample objects, selects enemies narrower than `32`, deletes all enemies using one condition, and reopens the file to read the persisted survivor. Output recorded from the same run:

```text
CSV sample after insert: [demo_slime, demo_skeleton, demo_potion]
CSV enemies narrower than 32: [demo_slime]
CSV sample after deleting enemies: [demo_potion]
CSV sample after reopening: [demo_potion]
Text sample after insert: [demo_slime, demo_skeleton, demo_potion]
Text enemies narrower than 32: [demo_slime]
Text sample after deleting enemies: [demo_potion]
Text sample after reopening: [demo_potion]
Expected missing-file error: File located in <temporary directory>/missing.csv is not found
```

All sample files are created in a temporary directory and removed afterward; the bundled CSV, text, and SQLite data remain unchanged.

<details>
<summary><b>Recreating the SQLite database from the script</b></summary>

<br>

The SQL script can be executed in an empty SQLite database using a SQLite editor or the optional SQLite CLI:

```shell
sqlite3 src/main/resources/recreated_game_objects.db ".read src/main/resources/game_objects.sql"
```

Use a new database file for this command and change the SQLite path in `Main` to read it. The recreated database contains the same records as the included one.

</details>

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Architecture and design decisions

The project uses a **ports and adapters** architecture:

| Layer | Components |
| --- | --- |
| Domain model | `GameObject`, `GameObjectType`, `GameObjectField`, `Condition` |
| Output port | `DatabaseClient` |
| Persistence adapters | `SqlDatabaseClient` (relational), `FileDatabaseClient` (nonrelational), `InMemoryDatabase` (memory) |
| Entry point | `Main` creates adapters, compares full and filtered reads through the port, and demonstrates file operations on temporary data |

This small application does not introduce a separate application service.

```mermaid
flowchart TD
    Main["Main: create clients, read, and compare"] --> Port["DatabaseClient (port)"]
    Port --> Domain["GameObject, Condition (domain)"]
    SQL[SqlDatabaseClient] -. implements .-> Port
    File[FileDatabaseClient] -. implements .-> Port
    Memory[InMemoryDatabase] -. implements .-> Port
    SQL --> JDBC["Relational sentences and JDBC"]
    JDBC --> SQLite[(SQLite)]
    File --> Parser["FileParser and nonrelational operations"]
    Parser --> CSV["CSV: semicolon delimiter"]
    Parser --> Text["Text: colon delimiter"]
    Memory --> List["List of GameObject"]
```

### A port shaped by the domain

The port only states what the application needs: every game object, or the game objects matching some conditions. It does not mention SQL, files, sentences, or result mapping.

```java
public interface DatabaseClient extends AutoCloseable {

    List<GameObject> gameObjects();

    default List<GameObject> gameObjectsBy(List<Condition> conditions) {
        return gameObjects().stream()
                .filter(g -> conditions.stream().allMatch(c -> c.isValid(g)))
                .toList();
    }
}
```

- **`gameObjectsBy` has a default implementation** that filters in memory. Any adapter gets filtering for free; `FileDatabaseClient` and `InMemoryDatabase` use it.
- **Adapters can override it** to push the filter down to the storage. `SqlDatabaseClient` translates the conditions into a parameterized `WHERE` clause, so SQLite only returns the matching rows.

### Conditions are data, not lambdas

A `Condition` is a record holding a **field**, an **operator**, and a **value**:

```java
public record Condition(GameObjectField field, Operator operator, Object value)
```

Because it describes the comparison instead of computing it, each adapter can translate the same condition in its own way:

| Condition | In memory | SQLite |
| --- | --- | --- |
| `Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)` | `type == ENEMY` | `type = ?` bound to `'ENEMY'` |
| `Condition.valueLessThan(GameObjectField.WIDTH, 32.0, false)` | `width < 32.0` | `width < ?` bound to `32.0` |

The constructor rejects missing parts and values of the wrong type for the field (for example `WIDTH` with `"dragon"` or with the `Integer` `32`), so invalid conditions fail where they are created instead of inside an adapter.

| Condition factory | Operator |
| --- | --- |
| `ofValue(field, value)` | `EQUALS` |
| `valueDifferentFrom(field, value)` | `DIFFERENT` |
| `valueLessThan(field, value, inclusive)` | `LESS_THAN`, or `LESS_OR_EQUAL` when `inclusive` is `true` |
| `valueGreaterThan(field, value, inclusive)` | `GREATER_THAN`, or `GREATER_OR_EQUAL` when `inclusive` is `true` |

A list of conditions is combined with `AND`, and an empty list returns every object.

### Adapter-specific APIs

Each adapter keeps its own richer API for code that deliberately chooses that storage:

| Client | Extra methods | Accepted operation types |
| --- | --- | --- |
| `SqlDatabaseClient` | `executeQuery`, `executeUpdate` | `RelationalQuery`, `RelationalUpdate`: SQL statements with parameters and result mapping |
| `FileDatabaseClient` | `executeQuery`, `executeUpdate` | `NonRelationalQuery`, `NonRelationalUpdate`: operations over lists of domain objects |

Code that only needs to read uses the `DatabaseClient` type and works with any adapter. The file samples in `Main` declare a `FileDatabaseClient` because they insert and delete, so that coupling is explicit.

### Why the design can support other storage mechanisms

- **Another SQL database (e.g. MySQL)** could keep the same domain model, port, and relational sentences. Supporting it would require its JDBC driver, connection configuration, a compatible schema, and a new `Dialect` value. `Dialect` currently contains only SQLite.
- **Nonrelational storage** could implement the port with another adapter. Only `gameObjects()` is mandatory; filtering comes from the default method. A format such as JSON would need its own parsing and writing implementation.

> [!NOTE]
> These are extension points of the design. MySQL and JSON adapters are **not** implemented in this repetition. `InMemoryDatabase` shows the minimum such an adapter needs.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## How the clients work

### Relational client

```mermaid
flowchart LR
    A["connectTo(path, SQLITE)"] --> B["gameObjects() / gameObjectsBy(conditions)"]
    B --> C["SqlSelect + conditions"]
    C --> D["PreparedStatement / Statement"]
    D --> E[ResultSet]
    E --> F["ResultMapper → GameObject"]
```

1. `SqlDatabaseClient.connectTo(path, Dialect.SQLITE)` builds a JDBC URL and opens a connection through `DriverManager`.
2. `gameObjects()` executes a `SqlSelect` without filters, which produces `SELECT * FROM game_objects`.
3. `gameObjectsBy(conditions)` adds every condition to a `SqlSelect`. Each one becomes a clause such as `width < ?`, and the clauses are joined with `AND`.
4. The column name comes from a fixed mapping inside `SqlSelect` (`ID → identifier`, `WIDTH → width`, …) and never from input. Values are converted to their stored form (`GameObjectType` to its name, `Boolean` to `1`/`0`) and bound as parameters.
5. The client creates a `PreparedStatement` when parameters exist and binds their values with `setObject`. Without parameters, it creates a regular `Statement`.
6. The query mapper reads each `ResultSet` row and constructs a `GameObject`. The `ResultSet` never leaves the adapter.
7. Statements and result sets are closed with try-with-resources, and closing the client closes its connection.

| Sentence | Behavior |
| --- | --- |
| `SqlSelect` | Equality filters from `addParam` and domain `Condition`s from `addCondition`, combined with `AND` |
| `SqlInsert` | Inserts a game object |
| `SqlDelete` | Deletes rows matching its conditions |

> [!CAUTION]
> Parameter values are always bound separately from the SQL text. Column names passed to `addParam` are not bound, so they must remain application-controlled. Column names produced from a `Condition` come from the fixed field mapping.

### Nonrelational file client

```mermaid
flowchart LR
    A["from(path, delimiter)"] --> B["gameObjects()"]
    B --> C[BufferedReader]
    C --> D["FileParser.deserialize()"]
    D --> E[GameObject]
```

1. `FileDatabaseClient.from(path, delimiter)` creates the client and its `FileParser`.
2. `gameObjects()` opens a `BufferedReader` and reads the file line by line, skipping empty lines.
3. `FileParser.deserialize()` splits each line using the configured delimiter and constructs a `GameObject`.
4. `gameObjectsBy(conditions)` uses the port's default in-memory filter.
5. For updates, `executeUpdate()` reads the current contents and passes them to `NonRelationalUpdate.operate()`. The client serializes the returned list and **replaces the file contents**, so an update returns the complete state that should remain.
6. `executeQuery()` reads the objects, invokes `NonRelationalQuery.operate()`, and returns the result without writing the file.

`FileSelect` and `FileDelete` use the same domain `Condition`s as the port:

```java
List<GameObject> enemies = database.executeQuery(new FileSelect()
        .addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY))
        .addCondition(Condition.valueLessThan(GameObjectField.WIDTH, 32.0, false)));

database.executeUpdate(new FileDelete()
        .addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)));
```

`FileSelect` and `FileDelete` both require every condition to match (`AND`). Selecting without conditions returns every object; deleting without conditions leaves the contents unchanged. `FileInsert` appends the new objects to the existing contents.

Readers and writers are scoped to their operations, so `FileDatabaseClient.close()` has no persistent resource to close. Opening a client does not truncate its file.

### Errors and resource management

| Failure | Raised as |
| --- | --- |
| SQL connection, execution, or mapping | `RuntimeException` wrapping the original `SQLException` |
| File access | `FileClientException` |
| Invalid numeric value or unknown object type | `FileParserException` |
| Invalid condition (missing part or wrong value type) | `IllegalArgumentException` |

These failures are never converted into successful empty reads. `Main` uses try-with-resources for all clients, and the domain model contains no JDBC connection, `ResultSet`, or file-handling code.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Project structure

<details open>
<summary><b>Source tree</b></summary>

```text
src/
├── main/
│   ├── java/reivajh06/kata6/
│   │   ├── Main.java
│   │   ├── domain/
│   │   │   ├── Condition.java
│   │   │   └── model/
│   │   │       ├── GameObject.java
│   │   │       ├── GameObjectField.java
│   │   │       └── GameObjectType.java
│   │   ├── ports/
│   │   │   └── DatabaseClient.java
│   │   └── adapters/
│   │       ├── relational/
│   │       │   ├── RelationalSentence.java
│   │       │   ├── RelationalQuery.java
│   │       │   ├── RelationalUpdate.java
│   │       │   └── sql/
│   │       │       ├── SqlDatabaseClient.java
│   │       │       ├── SqlSentence.java
│   │       │       ├── ResultMapper.java
│   │       │       ├── Dialect.java
│   │       │       └── sqlite/
│   │       │           ├── queries/SqlSelect.java
│   │       │           └── updates/
│   │       │               ├── SqlInsert.java
│   │       │               └── SqlDelete.java
│   │       └── non_relational/
│   │           ├── NonRelationalSentence.java
│   │           ├── NonRelationalQuery.java
│   │           ├── NonRelationalUpdate.java
│   │           ├── in_memory/
│   │           │   └── InMemoryDatabase.java
│   │           └── file/
│   │               ├── FileDatabaseClient.java
│   │               ├── FileParser.java
│   │               ├── FileClientException.java
│   │               ├── FileParserException.java
│   │               ├── queries/FileSelect.java
│   │               └── updates/
│   │                   ├── FileInsert.java
│   │                   └── FileDelete.java
│   └── resources/
│       ├── game_objects.db
│       ├── game_objects.sql
│       ├── file_database.csv
│       └── file_database.text
└── test/java/reivajh06/kata6/
    ├── ports/DatabaseClientContractTest.java
    └── adapters/
        ├── sql/sqlite/SqlDatabaseClientTest.java
        ├── in_memory/InMemoryDatabaseTest.java
        └── file/
            ├── FileDatabaseClientTest.java
            └── TextDatabaseClientTest.java
```

</details>

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Verification and tests

### Automated verification

`mvn test` was run on **6 December 2026** for this revision: **117 tests, 0 failures, 0 errors**.

| Test suite | Tests | Main checks |
| --- | :-: | --- |
| `SqlDatabaseClientTest` | 25 | Reading, mapping, parameter binding, insert/delete, missing schema, connection/query failures, resource release, plus the shared contract |
| `FileDatabaseClientTest` | 39 | CSV reading, parsing errors, insertion, filtered queries, comparison boundaries, deletion persistence, multiple-condition semantics, empty files, failure handling, plus the shared contract |
| `TextDatabaseClientTest` | 39 | The same file checks using the `:` delimiter |
| `InMemoryDatabaseTest` | 14 | Insertion order, copies on creation and on read, dropped nulls, reading after closing, plus the shared contract |

- **Shared contract:** `DatabaseClientContractTest` is inherited by the SQLite, both file, and the in-memory suites, so every adapter is checked against the same domain fixtures. It covers reading every domain field, reading an empty store, and `gameObjectsBy` with seven condition sets: no conditions, equal and different enum, a boolean, a range on one field, conditions on two fields, and SQL text used as a value. Because SQLite translates conditions into SQL and the file adapters filter in memory, these cases verify that **every adapter returns the same objects for the same conditions**.
- **Isolation:** SQLite test databases are created from the included SQL script. File update and query tests use temporary files, verify survivors and existing records, and reopen the database to check persistence.
- **Read-only resources:** tests against the included file resources confirm that reading leaves their contents unchanged.
- **Injection:** SQL text passed as a query parameter, a delete value, an inserted name, or a condition value is treated as data.

Surefire writes local reports to `target/surefire-reports/`. The `target` directory is ignored by Git and is not part of the submission.

### Application verification

`Main` was run on **6 December 2026** with the run command from [Build and run](#build-and-run); its output is recorded in [Program output](#program-output). The three bundled stores return the same 139 objects and the same 25 filtered enemies, the in-memory client matches SQLite on all objects and on the 1 small collidable, the file samples produce the expected identifiers, and the missing-file sample reports the controlled error.

### Failure verification

The automated SQLite tests cover a database in a nonexistent parent directory, a database without the required schema, and an invalid query, and assert that failures preserve an `SQLException` cause. The file tests assert that missing-file reads and queries produce `FileClientException` without creating replacement files, and that a failing update leaves the original bytes unchanged.

<details>
<summary><b>Manual missing-database demonstration</b></summary>

<br>

1. Temporarily rename `game_objects.db`.
2. Run `Main`. SQLite may create a new empty database at the missing path; the query then fails because `game_objects` does not exist.
3. Delete that newly created empty file.
4. Restore the original name.

> [!NOTE]
> This procedure is provided for reproduction. Automated failure cases use temporary databases instead.

</details>

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Repetition history

This README documents **repetition 3**, tagged as [`v3.0.0`](https://github.com/Reivajh06/kata6/tree/v3.0.0). It repeats connection, query, row mapping, the output port, and execution from `Main`, and adds one variation: an in-memory adapter compared with SQLite. Its development can be followed through these commits:

| Commit | Third-repetition milestone |
| --- | --- |
| `90bfeeb` | Set up the Maven build and its dependencies |
| `2a84373` | Included the SQL script and SQLite database |
| `5cd7f2b` | Created the `GameObject` domain model |
| `ea55ea6` | Created `Condition` for field comparisons |
| `e836f7f` | Created the `DatabaseClient` output port |
| `780a7eb` | Created the SQL client with dialects and row mapping |
| `c1f4c30` | Created SQLite select, insert, and delete statements |
| `af8d0fc` | Tested the SQLite adapter against the shared contract |
| `8602ddc` | Created the file client and parser |
| `f34bb3b` | Included the CSV and text databases with their tests |
| `beb74a7` | Compared full and filtered reads of every client in `Main` |
| `eae88f6` | Variation: added the in-memory database |

### Repetition 2

Repetition 2 is tagged as [`v2.0.0`](https://github.com/Reivajh06/kata6/tree/v2.0.0). It repeats connection, query, row mapping, the output port, and execution from `Main`, and adds one variation: the same filtered query run on every client. Its development can be followed through these commits:

| Commit | Second-repetition milestone |
| --- | --- |
| `32f5dd0` | Configured the Maven project and its dependencies |
| `69aaa7d` | Added the SQL script and SQLite database |
| `ce46b73` | Added the `GameObject` domain model |
| `0e43bdf` | Added `Condition` to filter game objects |
| `9d46472` | Defined the `DatabaseClient` output port |
| `94dcd27` | Implemented the SQL client with dialect and result mapping |
| `9de8093` | Added SQLite select, insert, and delete sentences |
| `b0823cc` | Added the shared contract test and the SQLite tests |
| `c922460` | Implemented the file client and parser |
| `d4fd4f3` | Added the CSV and text databases with their tests |
| `f2c34e6` | Ran every database client from `Main` |
| `1cc8d8b` | Variation: ran the same filtered query on every client in `Main` |

### Repetition 1

Repetition 1 is tagged as [`v1.0.0`](https://github.com/Reivajh06/kata6/tree/v1.0.0). Its development can be followed through these key commits:

| Commit | First-repetition milestone |
| --- | --- |
| `b405e7a` | Introduced the database client port and SQLite adapter |
| `893774e` | Added automatic client closing and the JDBC dialect definition |
| `3bf8206` | Separated relational and nonrelational operation contracts |
| `08996f4` | Added both file databases to demonstrate delimiter configuration |
| `ffb5d85` | Added file adapter tests and the three-database comparison in `Main` |
| `d1aba74` | Added domain predicates and file selection |
| `99b0a89` | Fixed file insertion and deletion |

These commits describe the progression of a single repetition; they are not separate repetitions.

### Refinement: narrowing the port

The first version of the port was generic over the operation types (`DatabaseClient<U, Q>`) and exposed `executeQuery` and `executeUpdate`. Callers therefore had to build storage-specific sentences, so they still knew whether the storage was relational, and the query contracts imported the SQL adapter's `ResultMapper`.

The refinement moved those contracts into the adapters and reduced the port to `gameObjects()` and `gameObjectsBy(conditions)`. `Condition` moved to the domain and changed from a wrapped `Predicate` to a data record, so SQLite can translate it into a parameterized `WHERE` clause instead of loading every row.

Each finished repetition is marked with a tag. Open a tag to browse the code exactly as it was at the end of that repetition.

| Repetition | Tag | Status |
| :-: | :-: | --- |
| 1 | [`v1.0.0`](https://github.com/Reivajh06/kata6/tree/v1.0.0) | ✅ Implemented and tested |
| 2 | [`v2.0.0`](https://github.com/Reivajh06/kata6/tree/v2.0.0) | ✅ Implemented and tested |
| 3 | [`v3.0.0`](https://github.com/Reivajh06/kata6/tree/v3.0.0) | ✅ Implemented and tested |

> [!IMPORTANT]
> The assignment requires at least three identifiable repetitions with equivalent scope. Repetitions 2 and 3 should repeat connection, query, row mapping, the output port, and execution from `Main`, with only small variations such as data or a simple filter.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Current scope and limitations

| Area | Status |
| --- | --- |
| SQLite reading and filtering through the port | ✅ Implemented and tested |
| File reading and filtering through the port | ✅ Implemented and tested |
| SQLite insert and delete (adapter API) | ✅ Implemented and tested |
| File insert, select, and delete (adapter API) | ✅ Implemented and tested |
| In-memory reading and filtering through the port | ✅ Implemented and tested |
| Bundled data snapshots in sync | ✅ Same 139 records in all three stores |
| Other SQL engines and file formats | 💡 Possible extensions |

- **Enum ordering:** ordering operators on `TYPE` (for example `LESS_THAN`) disagree between adapters. The in-memory filter compares enums by declaration order, while SQLite compares the stored names alphabetically. Equality and inequality agree, and the contract tests only use those for `TYPE`.
- **Leftover coupling between adapters:** `NonRelationalQuery` still declares a `mapper()` that returns the SQL adapter's `ResultMapper`, and `FileSelect` returns `null` for it. The file adapter never uses it.
- **Simple parsing:** the file parser handles the supplied delimiter-separated records. It does not implement CSV quoting or escaped delimiters, and `String.split()` interprets the delimiter as a regular expression.
- **Whole-file writes:** updates replace the file directly; there is no atomic replacement or concurrent-update coordination.
- **Autocommit flag:** `enableAutocommit()` and `disableAutocommit()` only toggle an internal flag; they do not call JDBC's `Connection.setAutoCommit()`. When the flag is enabled, the client calls `connection.commit()` after each statement, which the SQLite driver rejects while the connection is in its default auto-commit mode. The demonstrated reads and tests leave the flag disabled.
- **Non-selective variation filter:** every enemy in the bundled data is at least `30` wide, so the width condition of the repetition 2 query excludes nothing. The three clients agree, but the output does not show the width comparison discarding rows.
- **Dropped nulls:** `InMemoryDatabase` silently removes `null` entries when it is created instead of rejecting them, so a `null` produced upstream is not reported.
- **No synchronization:** the three supplied data snapshots are independent files that currently hold the same records. They are not kept in sync automatically; `Main` reports any future differences.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Explanatory video

> [!WARNING]
> **Video link: pending publication.** The assignment requires a video of no more than **7 minutes**, and its link must be added here before final submission.

The video should cover:

- [ ] The table or SQL script
- [ ] How a row becomes a `GameObject`
- [ ] The output port and the SQLite adapter
- [ ] How the same `Condition` becomes SQL in one adapter and an in-memory filter in the other
- [ ] A connection or reading failure
- [ ] Why the port was narrowed and the sentence API moved into the adapters
- [ ] The comparison output, including the filtered query run on every client
- [ ] The in-memory adapter and its comparison with SQLite
- [ ] File selection, deletion, and persistence using the temporary samples
- [ ] The repetition process

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>
