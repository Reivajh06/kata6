package reivajh06.kata6.adapters.sqlite;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import reivajh06.kata6.adapters.Dialect;
import reivajh06.kata6.adapters.ResultMapper;
import reivajh06.kata6.adapters.SqlDatabaseClient;
import reivajh06.kata6.adapters.sqlite.queries.SelectSentence;
import reivajh06.kata6.adapters.sqlite.updates.DeleteSentence;
import reivajh06.kata6.adapters.sqlite.updates.InsertSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.DatabaseClientContractTest;
import reivajh06.kata6.ports.QuerySentence;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SqlDatabaseClientTest extends DatabaseClientContractTest {

    private static final String SELECT_OBJECTS = """
            SELECT identifier, name, type, texture, width, height, collidable
            FROM game_objects
            """;

    @TempDir
    Path temporaryDirectory;

    private final List<DatabaseClient> openClients = new ArrayList<>();

    @AfterEach
    void closeClients() throws Exception {
        // The client keeps its connection open; release it so the temporary files can be deleted.
        for (DatabaseClient client : openClients) client.close();
    }

    @Override
    protected DatabaseClient clientWith(List<GameObject> objects) throws Exception {
        Path database = newDatabase();
        replaceRows(database, objects);
        return connectTo(database);
    }

    private DatabaseClient connectTo(Path database) {
        DatabaseClient client = SqlDatabaseClient.connectTo(database.toString(), Dialect.SQLITE);
        openClients.add(client);
        return client;
    }

    @Test
    void readsAndMapsRowsFromTheIncludedSqlScript() throws Exception {
        DatabaseClient client = connectTo(newDatabase());

        List<GameObject> actual = client.executeQuery(new SelectSentence());

        assertFalse(actual.isEmpty());
        assertTrue(actual.contains(new GameObject("enemy_slime", "Green Slime",
                GameObjectType.ENEMY, "sprites/enemies/slime.png", 32, 32, true)));
    }

    @Test
    void selectSentenceMapsEveryDomainField() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);

        for (GameObject expected : OBJECTS) {
            SelectSentence query = new SelectSentence();
            query.addParam("identifier", expected.id());

            assertEquals(List.of(expected), client.executeQuery(query));
        }
    }

    @Test
    void selectSentenceReturnsAnEmptyListForAnEmptyTableWithoutFilters() throws Exception {
        DatabaseClient client = clientWith(List.of());

        assertTrue(client.executeQuery(new SelectSentence()).isEmpty());
    }

    @Test
    void appliesMultipleBoundQueryParameters() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        SelectSentence query = new SelectSentence();
        query.addParam("type", "ENEMY");
        query.addParam("collidable", 1);

        List<GameObject> actual = client.executeQuery(query);

        assertRowsEqual(OBJECTS.subList(0, 2), actual);
    }

    @Test
    void returnsNoRowsWhenAFilterDoesNotMatch() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        SelectSentence query = new SelectSentence();
        query.addParam("identifier", "missing_identifier");

        assertTrue(client.executeQuery(query).isEmpty());
    }

    @Test
    void treatsSqlInsideAQueryParameterAsData() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        SelectSentence query = new SelectSentence();
        query.addParam("type", "ENEMY' OR 1=1 --");

        assertTrue(client.executeQuery(query).isEmpty());
        assertRowsEqual(OBJECTS, client.executeQuery(selectObjects("", List.of())));
    }

    @Test
    void reportsAMissingSchemaThroughTheReadingPort() {
        // SQLite creates an empty file on connection, but the missing schema must still be reported.
        DatabaseClient client = connectTo(temporaryDirectory.resolve("without-schema.db"));

        RuntimeException failure = assertThrows(RuntimeException.class, client::gameObjects);

        assertInstanceOf(SQLException.class, failure.getCause());
    }

    @Test
    void preservesTheSqlCauseWhenTheConnectionCannotBeOpened() {
        Path database = temporaryDirectory.resolve("missing-directory").resolve("objects.db");

        // The client opens its connection eagerly, so the failure surfaces when connecting.
        RuntimeException failure = assertThrows(RuntimeException.class, () -> connectTo(database));

        assertInstanceOf(SQLException.class, failure.getCause());
        assertNotNull(failure.getMessage());
        assertFalse(failure.getMessage().isBlank());
    }

    @Test
    void reportsAnInvalidQueryInsteadOfReturningAnEmptyList() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        QuerySentence<Integer> query = new MappedQuery<>(
                "SELECT COUNT(*) FROM missing_table", List.of(), row -> row.getInt(1));

        RuntimeException failure = assertThrows(RuntimeException.class,
                () -> client.executeQuery(query));

        assertInstanceOf(SQLException.class, failure.getCause());
    }

    @Test
    void releasesReadResourcesBeforeReturningMappedObjects() throws Exception {
        Path database = newDatabase();
        replaceRows(database, OBJECTS);
        DatabaseClient client = connectTo(database);

        List<GameObject> actual = client.executeQuery(selectObjects("", List.of()));

        assertExclusiveTransactionCanBeOpened(database);
        assertRowsEqual(OBJECTS, actual);
    }

    @Test
    void releasesResourcesAndPreservesTheCauseWhenMappingFails() throws Exception {
        Path database = newDatabase();
        DatabaseClient client = connectTo(database);
        SQLException mappingFailure = new SQLException("Cannot map this row");
        QuerySentence<GameObject> query = new MappedQuery<>(SELECT_OBJECTS, List.of(), row -> {
            throw mappingFailure;
        });

        RuntimeException failure = assertThrows(RuntimeException.class,
                () -> client.executeQuery(query));

        assertSame(mappingFailure, failure.getCause());
        assertExclusiveTransactionCanBeOpened(database);
    }

    @Test
    void persistsAnInsertAndKeepsQuotedSqlTextAsData() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        GameObject object = new GameObject("quoted_item",
                "O'Brien'); DROP TABLE game_objects; --", GameObjectType.ITEM,
                "sprites/quoted.png", 12.5, 16.25, false);

        client.executeUpdate(InsertSentence.ofGameObject(object));

        assertEquals(List.of(object), client.executeQuery(selectObjects(
                "WHERE identifier = ?", List.of(object.id()))));
        assertEquals(OBJECTS.size() + 1,
                client.executeQuery(selectObjects("", List.of())).size());
    }

    @Test
    void deletesEveryRowMatchingAllConditionsAndPreservesTheOthers() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        DeleteSentence deletion = new DeleteSentence();
        deletion.addParam("type", "ENEMY");
        deletion.addParam("collidable", 1);

        client.executeUpdate(deletion);

        // Two enemies match; a noncollidable enemy and a collidable item must survive.
        assertRowsEqual(OBJECTS.subList(2, 4),
                client.executeQuery(selectObjects("", List.of())));
    }

    @Test
    void preservesRowsWhenNoDeleteConditionMatches() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        DeleteSentence deletion = new DeleteSentence();
        deletion.addParam("identifier", "missing_identifier");

        client.executeUpdate(deletion);

        assertRowsEqual(OBJECTS, client.executeQuery(selectObjects("", List.of())));
    }

    @Test
    void treatsSqlInsideADeleteValueAsData() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);
        DeleteSentence deletion = new DeleteSentence();
        deletion.addParam("name", "' OR 1=1 --");

        client.executeUpdate(deletion);

        assertRowsEqual(OBJECTS, client.executeQuery(selectObjects("", List.of())));
    }

    @Test
    void deletesAGameObjectUsingTheSameStoredRepresentationsAsInsertion() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);

        client.executeUpdate(DeleteSentence.ofGameObject(OBJECTS.getFirst()));

        assertRowsEqual(OBJECTS.subList(1, OBJECTS.size()),
                client.executeQuery(selectObjects("", List.of())));
    }

    private Path newDatabase() throws Exception {
        Path database = temporaryDirectory.resolve(UUID.randomUUID() + ".db");
        String script;
        try (InputStream resource = getClass().getResourceAsStream("/game_objects.sql")) {
            assertNotNull(resource, "The distributable SQL script must be on the classpath");
            script = new String(resource.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database);
             Statement statement = connection.createStatement()) {
            // This supplied script has semicolons only at statement boundaries.
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) statement.execute(sql);
            }
        }
        return database;
    }

    private static void replaceRows(Path database, List<GameObject> objects) throws SQLException {
        // Arrange fixtures directly through JDBC so production insert bugs cannot mask read bugs.
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database);
             Statement statement = connection.createStatement();
             PreparedStatement insert = connection.prepareStatement("""
                     INSERT INTO game_objects
                         (identifier, name, type, texture, width, height, collidable)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """)) {
            statement.executeUpdate("DELETE FROM game_objects");
            for (GameObject object : objects) {
                insert.setString(1, object.id());
                insert.setString(2, object.name());
                insert.setString(3, object.type().name());
                insert.setString(4, object.texture());
                insert.setDouble(5, object.width());
                insert.setDouble(6, object.height());
                insert.setInt(7, object.collidable() ? 1 : 0);
                insert.executeUpdate();
            }
        }
    }

    private static QuerySentence<GameObject> selectObjects(String filter, List<?> parameters) {
        return new MappedQuery<>(SELECT_OBJECTS + filter + " ORDER BY identifier",
                parameters, SqlDatabaseClientTest::mapGameObject);
    }

    private static GameObject mapGameObject(ResultSet row) throws SQLException {
        return new GameObject(row.getString("identifier"), row.getString("name"),
                GameObjectType.valueOf(row.getString("type")), row.getString("texture"),
                row.getDouble("width"), row.getDouble("height"), row.getInt("collidable") != 0);
    }

    private static void assertRowsEqual(List<GameObject> expected, List<GameObject> actual) {
        assertEquals(expected.size(), actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    private static void assertExclusiveTransactionCanBeOpened(Path database) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database);
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout = 500");
            statement.execute("BEGIN EXCLUSIVE");
            statement.execute("ROLLBACK");
        }
    }

    private record MappedQuery<R>(String content, List<?> params, ResultMapper<R> mapper)
            implements QuerySentence<R> {
    }
}
