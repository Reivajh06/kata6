<div align="center">

# Kata 6 · SQLite Persistence

**Swap the storage, keep the domain.**<br>
A Java application that reads the same game objects from SQLite and from two delimited files through one shared database port.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-JDBC_3.53-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5.11-25A162?style=for-the-badge&logo=junit5&logoColor=white)

![Tests](https://img.shields.io/badge/tests-current_revision_not_run-orange?style=flat-square)
![Architecture](https://img.shields.io/badge/architecture-ports_%26_adapters-blueviolet?style=flat-square)
![Repetition](https://img.shields.io/badge/repetition-1_of_3-orange?style=flat-square)

[Quick start](#build-and-run) · [Architecture](#architecture-and-design-decisions) · [Tests](#verification-and-tests) · [Limitations](#current-scope-and-limitations)

</div>

---

## Table of contents

| | Section | | Section |
| :-: | --- | :-: | --- |
| 1 | [Objective and first repetition](#objective-and-first-repetition) | 7 | [Project structure](#project-structure) |
| 2 | [Requirements and dependencies](#requirements-and-dependencies) | 8 | [Verification and tests](#verification-and-tests) |
| 3 | [Build and run](#build-and-run) | 9 | [Repetition history](#repetition-history) |
| 4 | [Included databases and output](#included-databases-and-output) | 10 | [Current scope and limitations](#current-scope-and-limitations) |
| 5 | [Architecture and design decisions](#architecture-and-design-decisions) | 11 | [Explanatory video](#explanatory-video) |
| 6 | [How the clients work](#how-the-clients-work) | | |

---

## Objective and first repetition

This first repetition implements a Java application that reads game objects from **SQLite** and from **two local file databases**. Its objective is to replace the persistence mechanism while keeping the domain model and the application's reading contract stable.

**First-repetition milestone:** [`99b0a89`](https://github.com/Reivajh06/kata6/commit/99b0a89628d6c3c0b94dc33c3aa61a2a9e0d3036) (`Fixed insertion and delete file sentences`), the `develop` snapshot selected on **3 December 2026**, tagged [`repetition-1`](https://github.com/Reivajh06/kata6/tree/repetition-1). `master` includes this implementation and the milestone documentation.

`Main` reads the three databases through the `DatabaseClient` port, prints their object counts, and compares their contents. It then demonstrates file insertion, filtered selection, deletion, reopening, and a missing-file error using temporary sample files. The same `GameObject` model represents an object regardless of its storage format.

The exercise focuses on:

- 🔌 **Connecting** to SQLite and executing a query
- 🗺️ **Mapping** rows into domain objects
- 🧱 **Separating** the persistence adapters from the domain
- 🛡️ **Handling** errors and closing resources

Insert and delete operations extend this first implementation, while reading entities remains the common behavior demonstrated by all clients.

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
weapon_wooden_sword;Wooden Sword;WEAPON;sprites/weapons/wooden_sword.png;16.0;32.0;false
```

| | SQLite | CSV | Text |
| --- | :-: | :-: | :-: |
| Separator | — | `;` | `:` |
| Booleans | `1` / `0` | `true` / `false` | `true` / `false` |

### Program output

The first part of the output has this shape; counts and equality results depend on the current resource contents:

```text
SQLite: <count> game objects
CSV: <count> game objects
Text: <count> game objects
SQLite and CSV match: <true or false>
SQLite and text match: <true or false>
CSV and text match: <true or false>
```

The comparison groups objects by their complete record value and counts occurrences. It ignores row order, compares every domain field, and detects duplicate occurrences as well as missing or different objects. The source databases are independent snapshots and may differ. `Main` reads the supplied resources without modifying them.

### File operation samples

The next part demonstrates the same operations with `;` and `:` delimiters. Each demonstration starts with an empty temporary file, inserts three sample objects, selects enemies narrower than `32`, deletes all enemies using one condition, and reopens the file to read the persisted survivor.

Expected CSV sample output, derived from the example data rather than a recorded execution:

```text
CSV sample after insert: [demo_slime, demo_skeleton, demo_potion]
CSV enemies narrower than 32: [demo_slime]
CSV sample after deleting enemies: [demo_potion]
CSV sample after reopening: [demo_potion]
```

The text sample prints the same identifiers with a `Text` prefix. A final missing-file sample catches `FileClientException` and prints its message. All sample files are created in a temporary directory and removed afterward; the bundled CSV, text, and SQLite data remain unchanged.

The samples start from empty files to keep their results independent of the bundled snapshots. In the first-repetition milestone, insertion preserves existing objects, and deletion removes only objects matching every configured condition. Both behaviors are covered by the file test suites; the samples use a single deletion condition for readability.

<details>
<summary><b>Recreating the SQLite database from the script</b></summary>

<br>

The SQL script can be executed in an empty SQLite database using a SQLite editor or the optional SQLite CLI:

```shell
sqlite3 src/main/resources/recreated_game_objects.db ".read src/main/resources/game_objects.sql"
```

Use a new database file for this command and change the SQLite path in `Main` to read it.

> [!WARNING]
> The script supplies only the initial seed data. Later demonstration inserts in the included database and files are separate from it, so recreating a database can change the comparison output.

</details>

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Architecture and design decisions

The project uses a **ports and adapters** architecture:

| Layer | Components |
| --- | --- |
| Domain model | `GameObject`, `GameObjectType` |
| Output port | `DatabaseClient` |
| Persistence adapters | `SqlDatabaseClient`, `FileDatabaseClient` |
| Entry point | `Main` creates adapters, compares reads through the port, and demonstrates file operations on temporary data |

This small application does not introduce a separate application service.

```mermaid
flowchart TD
    Main["Main: create clients, read, and compare"] --> Port["DatabaseClient&lt;U, Q&gt;"]
    SQL[SqlDatabaseClient] -. implements .-> Port
    File[FileDatabaseClient] -. implements .-> Port
    SQL --> JDBC[JDBC and relational sentences]
    JDBC --> SQLite[(SQLite)]
    File --> Parser[FileParser and nonrelational operations]
    Parser --> CSV["CSV: semicolon delimiter"]
    Parser --> Text["Text: colon delimiter"]
    Port --> Domain[GameObject domain model]
```

### A common port with two types of client

The port defines the common reading method and lets each client specify its accepted update and query types:

```java
public interface DatabaseClient<U, Q> extends AutoCloseable {

    List<GameObject> gameObjects();

    void executeUpdate(U update);

    <R> List<R> executeQuery(Q query);
}
```

| Client | Port specialization | Accepted operation types |
| --- | --- | --- |
| `SqlDatabaseClient` | `DatabaseClient<RelationalUpdate, RelationalQuery>` | SQL statements with parameters and query result mapping |
| `FileDatabaseClient` | `DatabaseClient<NonRelationalUpdate, NonRelationalQuery>` | Operations over lists of domain objects |

This distinction defines two types of database client:

- **Relational clients** execute relational sentences: statement text, parameters, and a way to map the result.
- **Nonrelational clients** operate on stored objects without requiring SQL. A file insertion should not need to build an SQL string.

The generic parameters keep these operation families separate at the client API. The comparison in `Main` uses `DatabaseClient<?, ?>` because it only needs the shared `gameObjects()` method. The file samples use `DatabaseClient<NonRelationalUpdate, NonRelationalQuery>` to execute the corresponding update and query types.

### Why the design can support other storage mechanisms

- **Another SQL database (e.g. MySQL)** could keep the same domain model and relational operation contracts. Supporting it would require its JDBC driver, connection configuration, compatible schema, and any database-specific statements. `Dialect` currently contains only SQLite, and `gameObjects()` currently creates the SQLite `SqlSelect`, so MySQL support would require implementation changes rather than just a configuration value.
- **Nonrelational storage** could implement the same port with another file adapter. The current file client already supports the CSV and text resources by changing the delimiter. A format such as JSON would need its own parsing and writing implementation while preserving the domain objects and common reading method.

> [!NOTE]
> These are extension points of the design. MySQL and JSON adapters are **not** implemented in this repetition.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## How the clients work

### Relational client

```mermaid
flowchart LR
    A["connectTo(path, SQLITE)"] --> B["gameObjects()"]
    B --> C[SqlSelect]
    C --> D["PreparedStatement / Statement"]
    D --> E[ResultSet]
    E --> F["ResultMapper → GameObject"]
```

1. `SqlDatabaseClient.connectTo(path, Dialect.SQLITE)` builds a JDBC URL and opens a connection through `DriverManager`.
2. `gameObjects()` executes a `SqlSelect`, which produces `SELECT * FROM game_objects` when no filters are specified.
3. A `RelationalSentence` provides `content()` and `params()`. Its `RelationalQuery` subtype also provides a `ResultMapper`.
4. The client creates a `PreparedStatement` when parameters exist and binds their values with `setObject`. Without parameters, it creates a regular `Statement`.
5. The query mapper reads each `ResultSet` row and constructs a `GameObject`, converting the stored type, dimensions, and boolean into their Java representations.
6. The method returns a list of domain objects. Statements and result sets are closed with try-with-resources, and closing the client closes its connection.

| Sentence | Behavior |
| --- | --- |
| `SqlSelect` | Equality filters combined with `AND` |
| `SqlInsert` | Inserts a game object |
| `SqlDelete` | Deletes rows matching its conditions |

> [!CAUTION]
> Parameter values are bound separately from the SQL text, but column names supplied to the statement builders are not. They must remain application-controlled.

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
4. The client returns the list and closes the reader automatically.
5. For updates, `executeUpdate()` reads the current contents and passes them to `NonRelationalUpdate.operate()`.
6. The client serializes the list returned by the update and **replaces the file contents**, writing one object per line. An update must therefore return the complete state that should remain in the database.
7. `executeQuery()` reads the objects, invokes `NonRelationalQuery.operate()`, and returns the result without writing the file.

`Condition` wraps a `Predicate<GameObject>`. Conditions use domain property references rather than database column names:

```java
List<GameObject> enemies = database.executeQuery(new FileSelect()
        .addCondition(Condition.ofValue(GameObject::type, GameObjectType.ENEMY))
        .addCondition(Condition.valueLessThan(GameObject::width, 32.0, false)));

database.executeUpdate(new FileDelete()
        .addCondition(Condition.ofValue(GameObject::type, GameObjectType.ENEMY)));
```

| Condition factory | Meaning |
| --- | --- |
| `ofValue(mapper, value)` | Property equals the supplied value |
| `valueDifferentFrom(mapper, value)` | Property differs from the supplied value |
| `valueLessThan(mapper, value, inclusive)` | Property is below the bound, including equality when `inclusive` is `true` |
| `valueGreaterThan(mapper, value, inclusive)` | Property is above the bound, including equality when `inclusive` is `true` |

Use a value matching the property's Java type: for example, `GameObjectType.ENEMY`, `true`, or `32.0` for a `double` dimension. `FileSelect` and `FileDelete` require every added condition to match (`AND`). Selecting without conditions returns every object, while deleting without conditions leaves the contents unchanged. `FileInsert` adds its new objects to the current contents and returns the complete collection for persistence.

Readers and writers are scoped to their operations, so `FileDatabaseClient.close()` has no persistent resource to close. Opening a client does not truncate its file.

### Errors and resource management

| Failure | Raised as |
| --- | --- |
| SQL connection, execution, or mapping | `RuntimeException` wrapping the original `SQLException` |
| File access | `FileClientException` |
| Invalid numeric value or unknown object type | `FileParserException` |

These failures are never converted into successful empty reads. `Main` uses try-with-resources for all three clients, and the domain model contains no JDBC connection, `ResultSet`, or file-handling code.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Project structure

<details open>
<summary><b>Source tree</b></summary>

```text
src/
├── main/
│   ├── java/reivajh06/kata6/
│   │   ├── Main.java
│   │   ├── domain/model/
│   │   │   ├── GameObject.java
│   │   │   └── GameObjectType.java
│   │   ├── ports/
│   │   │   ├── DatabaseClient.java
│   │   │   ├── RelationalSentence.java
│   │   │   ├── RelationalQuery.java
│   │   │   ├── RelationalUpdate.java
│   │   │   ├── NonRelationalSentence.java
│   │   │   ├── NonRelationalQuery.java
│   │   │   └── NonRelationalUpdate.java
│   │   └── adapters/
│   │       ├── sql/
│   │       │   ├── SqlDatabaseClient.java
│   │       │   ├── SqlSentence.java
│   │       │   ├── ResultMapper.java
│   │       │   ├── Dialect.java
│   │       │   └── sqlite/
│   │       │       ├── queries/SqlSelect.java
│   │       │       └── updates/
│   │       │           ├── SqlInsert.java
│   │       │           └── SqlDelete.java
│   │       └── file/
│   │           ├── FileDatabaseClient.java
│   │           ├── FileParser.java
│   │           ├── Condition.java
│   │           ├── FileClientException.java
│   │           ├── FileParserException.java
│   │           ├── queries/FileSelect.java
│   │           └── updates/
│   │               ├── FileInsert.java
│   │               └── FileDelete.java
│   └── resources/
│       ├── game_objects.db
│       ├── game_objects.sql
│       ├── file_database.csv
│       └── file_database.text
└── test/java/reivajh06/kata6/
    ├── ports/DatabaseClientContractTest.java
    └── adapters/
        ├── sql/sqlite/SqlDatabaseClientTest.java
        └── file/
            ├── FileDatabaseClientTest.java
            └── TextDatabaseClientTest.java
```

</details>

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Verification and tests

### Automated verification

The tests and `Main` examples were updated on **3 December 2026**. **They have not been compiled or run for this revision.** The previous passing-test badge has been removed because it does not describe the expanded suite or the current update behavior.

| Test suite | Main checks |
| --- | --- |
| `SqlDatabaseClientTest` | Reading, mapping, parameter binding, insert/delete, missing schema, connection/query failures, resource release |
| `FileDatabaseClientTest` | CSV reading, parsing errors, insertion preservation, filtered queries, comparison boundaries, deletion persistence, multiple-condition semantics, empty files, and failure handling |
| `TextDatabaseClientTest` | The same file checks using the `:` delimiter, including the inherited parameterized condition cases |

Run the current suite with `mvn test`. Commit [`99b0a89`](https://github.com/Reivajh06/kata6/commit/99b0a89628d6c3c0b94dc33c3aa61a2a9e0d3036) fixes the earlier insertion-preservation and combined-deletion-condition regressions. It also removes the resource test's assumption that a particular slime object must exist in every supplied file. These changes have been inspected statically; no new passing-test result is claimed here.

- **Shared contract:** `DatabaseClientContractTest` defines checks for reading every domain field and reading an empty store. The SQLite and both file suites inherit them, so every adapter is checked against the same domain fixtures. `TextDatabaseClientTest` reuses the file suite and only changes its delimiter.
- **Isolation:** SQLite test databases are created from the included SQL script. File update and query tests use temporary files, verify survivors and existing records, and reopen the database to check persistence.
- **Read-only resources:** tests against the included file resources confirm that reading leaves their contents unchanged.
- **Conditions:** parameterized file queries exercise enum, string, boolean, and numeric equality, inequality, and strict/inclusive numeric comparisons. Both delimiter suites inherit these cases.
- **Deletion:** checks cover one and multiple conditions, no matches, no conditions, removing all rows, an empty database, repeated deletion, and preserving the file when condition evaluation fails.

Surefire writes local reports to `target/surefire-reports/`. The `target` directory is ignored by Git and is not part of the submission.

### Application verification

The updated `Main` has not been executed for this revision. Run the command in [Build and run](#build-and-run) to compare the supplied snapshots and execute the isolated file samples. The sample identifiers above are expected values, not captured output from a new run.

### Failure verification

The automated SQLite tests cover a database in a nonexistent parent directory, a database without the required schema, and an invalid query, and assert that failures preserve an `SQLException` cause. The file tests assert that missing-file reads and queries produce `FileClientException` without creating replacement files. A condition-evaluation failure during deletion must leave the original bytes unchanged. The updated suite still needs to be run.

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

This README documents **repetition 1**, whose implementation snapshot is [`99b0a89`](https://github.com/Reivajh06/kata6/commit/99b0a89628d6c3c0b94dc33c3aa61a2a9e0d3036) on `develop`, marked by the annotated tag [`repetition-1`](https://github.com/Reivajh06/kata6/tree/repetition-1). The tag points to the implementation commit, independently of later README-only updates on `master`.

Its development can be followed through these key commits:

| Commit | First-repetition milestone |
| --- | --- |
| `b405e7a` | Introduced the database client port and SQLite adapter |
| `893774e` | Added automatic client closing and the JDBC dialect definition |
| `3bf8206` | Separated relational and nonrelational operation contracts |
| `08996f4` | Added both file databases to demonstrate delimiter configuration |
| `ffb5d85` | Added file adapter tests and the three-database comparison in `Main` |
| `d1aba74` | Added domain predicates and file selection |
| `429c189` | Added file deletion, query execution, expanded tests, and isolated file samples |
| [`99b0a89`](https://github.com/Reivajh06/kata6/commit/99b0a89628d6c3c0b94dc33c3aa61a2a9e0d3036) | **First-repetition milestone:** fixed file insertion and deletion semantics and updated the resource test |

The first-repetition snapshot includes SQLite and delimited-file reading, row mapping, the shared output port, file conditions, update operations, demonstration samples, and automated test coverage. Test execution status is documented separately in [Verification and tests](#verification-and-tests).

These commits describe the progression of a single repetition; they are not separate repetitions.

| Repetition | Status |
| :-: | --- |
| 1 | ✅ Implementation marked at `99b0a89` · tag [`repetition-1`](https://github.com/Reivajh06/kata6/tree/repetition-1) |
| 2 | ⏳ Pending |
| 3 | ⏳ Pending |

> [!IMPORTANT]
> The assignment requires at least three identifiable repetitions with equivalent scope. Repetitions 2 and 3 should repeat connection, query, row mapping, the output port, and execution from `Main`, with only small variations such as data or a simple filter.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Current scope and limitations

| Area | Status |
| --- | --- |
| SQLite reading, insert, delete | ✅ Implemented |
| Delimited file reading and filtered selection | Implemented; expanded query tests not run |
| File deletion and replacement writes | Implemented with combined `AND` conditions |
| File insertion into an empty store | Implemented |
| File insertion preserving existing rows | Fixed in the first-repetition milestone; covered by tests |
| Other SQL engines and file formats | 💡 Possible extensions |

- **Simple parsing:** the file parser handles the supplied delimiter-separated records. It does not implement CSV quoting or escaped delimiters, and `String.split()` interprets the delimiter as a regular expression.
- **Whole-file writes:** updates replace the file directly; there is no atomic replacement or concurrent-update coordination.
- **Port coupling:** the domain is independent of storage, but the query contracts, including `NonRelationalQuery`, still reference `adapters.sql.ResultMapper`. This SQL-related coupling in the port layer could be removed in a future refinement.
- **Autocommit flag:** `enableAutocommit()` and `disableAutocommit()` only toggle an internal flag; they do not call JDBC's `Connection.setAutoCommit()`. When the flag is enabled, the client calls `connection.commit()` after each statement, which the SQLite driver rejects while the connection is in its default auto-commit mode. The demonstrated reads and tests leave the flag disabled.
- **No synchronization:** the three supplied data snapshots are not kept in sync automatically. `Main` reports their differences.

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>

## Explanatory video

> [!WARNING]
> **Video link: pending publication.** The assignment requires a video of no more than **7 minutes**, and its link must be added here before final submission.

The video should cover:

- [ ] The table or SQL script
- [ ] How a row becomes a `GameObject`
- [ ] The output port and the SQLite adapter
- [ ] A connection or reading failure
- [ ] How the file adapters reuse the reading contract
- [ ] The relational/nonrelational split
- [ ] The comparison output
- [ ] File selection, deletion, and persistence using the temporary samples
- [ ] The repetition process

<p align="right"><a href="#kata-6--sqlite-persistence">↑ Back to top</a></p>
