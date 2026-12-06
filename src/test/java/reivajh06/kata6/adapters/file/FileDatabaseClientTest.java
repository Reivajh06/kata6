package reivajh06.kata6.adapters.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import reivajh06.kata6.adapters.non_relational.NonRelationalUpdate;
import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.adapters.non_relational.file.FileClientException;
import reivajh06.kata6.adapters.non_relational.file.FileDatabaseClient;
import reivajh06.kata6.adapters.non_relational.file.FileParserException;
import reivajh06.kata6.adapters.non_relational.file.queries.FileSelect;
import reivajh06.kata6.adapters.non_relational.file.updates.FileDelete;
import reivajh06.kata6.adapters.non_relational.file.updates.FileInsert;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectField;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClientContractTest;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileDatabaseClientTest extends DatabaseClientContractTest {

	@TempDir
	Path temporaryDirectory;

	protected String delimiter() {
		return ";";
	}

	private Path databasePath() {
		return temporaryDirectory.resolve("file_database" + (delimiter().equals(";") ? ".csv" : ".text"));
	}

	@Override
	protected FileDatabaseClient clientWith(List<GameObject> gameObjects) throws Exception {
		List<String> lines = gameObjects.stream()
				.map(gameObject -> String.join(
						delimiter(),
						gameObject.id(),
						gameObject.name(),
						gameObject.type().name(),
						gameObject.texture(),
						Double.toString(gameObject.width()),
						Double.toString(gameObject.height()),
						Boolean.toString(gameObject.collidable())
				))
				.toList();

		Files.write(databasePath(), lines);
		return FileDatabaseClient.from(databasePath().toString(), delimiter());
	}

	@Test
	void readsTheIncludedDatabase() throws Exception {
		Path database = Path.of("src/main/resources", delimiter().equals(";") ? "file_database.csv" : "file_database.text");
		byte[] originalContent = Files.readAllBytes(database);
		List<String> expectedIdentifiers = Files.readAllLines(database).stream()
				.filter(line -> !line.isEmpty())
				.map(line -> line.split(Pattern.quote(delimiter()), 2)[0])
				.toList();

		try(FileDatabaseClient client = FileDatabaseClient.from(database.toString(), delimiter())) {
			List<GameObject> gameObjects = client.gameObjects();

			assertFalse(expectedIdentifiers.isEmpty(), "The included database must contain records");
			assertEquals(expectedIdentifiers, gameObjects.stream().map(GameObject::id).toList(),
					"Every included record must be read in file order, including repeated identifiers");
		}

		assertArrayEquals(originalContent, Files.readAllBytes(database));
	}

	@Test
	void readsRepeatedlyWithoutChangingTheFile() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			byte[] originalContent = Files.readAllBytes(databasePath());

			assertEquals(OBJECTS, client.gameObjects());
			assertEquals(OBJECTS, client.gameObjects());
			assertArrayEquals(originalContent, Files.readAllBytes(databasePath()));
		}
	}

	@Test
	void reportsAMissingFile() {
		Path database = temporaryDirectory.resolve("missing.csv");

		try(FileDatabaseClient client = FileDatabaseClient.from(database.toString(), delimiter())) {
			FileClientException failure = assertThrows(FileClientException.class, client::gameObjects);

			assertInstanceOf(FileNotFoundException.class, failure.getCause());
			assertTrue(failure.getMessage().contains(database.toString()));
			assertFalse(Files.exists(database));
		}
	}

	@Test
	void reportsAnInvalidGameObjectType() throws Exception {
		Files.writeString(databasePath(), String.join(delimiter(),
				"invalid", "Unknown", "UNKNOWN", "sprites/unknown.png", "16", "20", "true"
		));

		try(FileDatabaseClient client = FileDatabaseClient.from(databasePath().toString(), delimiter())) {
			FileParserException failure = assertThrows(FileParserException.class, client::gameObjects);

			assertInstanceOf(IllegalArgumentException.class, failure.getCause());
		}
	}

	@Test
	void reportsAnInvalidDimension() throws Exception {
		Files.writeString(databasePath(), String.join(delimiter(),
				"invalid", "Potion", "ITEM", "sprites/potion.png", "invalid", "20", "false"
		));

		try(FileDatabaseClient client = FileDatabaseClient.from(databasePath().toString(), delimiter())) {
			FileParserException failure = assertThrows(FileParserException.class, client::gameObjects);

			assertInstanceOf(NumberFormatException.class, failure.getCause());
		}
	}

	@Test
	void persistsAnInsertAndPreservesExistingRows() throws Exception {
		GameObject gameObject = new GameObject(
				"item_two", "Mana Potion", GameObjectType.ITEM,
				"sprites/mana.png", 12.5, 16.25, false
		);
		List<GameObject> expected = new ArrayList<>(OBJECTS);
		expected.add(gameObject);

		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			client.executeUpdate(new FileInsert().add(gameObject));
			assertEquals(expected, client.gameObjects());
		}

		try(FileDatabaseClient client = FileDatabaseClient.from(databasePath().toString(), delimiter())) {
			assertEquals(expected, client.gameObjects());
		}
	}

	@Test
	void insertsIntoAnEmptyDatabase() throws Exception {
		try(FileDatabaseClient client = clientWith(List.of())) {
			client.executeUpdate(new FileInsert().add(OBJECTS.getFirst()));

			assertEquals(List.of(OBJECTS.getFirst()), client.gameObjects());
		}
	}

	@Test
	void insertsMultipleObjectsWithoutDuplicatingExistingRows() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS.subList(0, 1))) {
			client.executeUpdate(new FileInsert(new ArrayList<>(OBJECTS.subList(1, 3))));
			client.executeUpdate(new FileInsert().add(OBJECTS.getLast()));

			assertEquals(OBJECTS, client.gameObjects());
		}
	}

	@Test
	void selectsAllObjectsWithoutChangingTheFile() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			byte[] originalContent = Files.readAllBytes(databasePath());

			List<GameObject> actual = client.executeQuery(new FileSelect());

			assertEquals(OBJECTS, actual);
			assertArrayEquals(originalContent, Files.readAllBytes(databasePath()));
		}
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("domainConditions")
	void selectsUsingDomainConditions(String description, Condition condition, List<GameObject> expected) throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			byte[] originalContent = Files.readAllBytes(databasePath());

			List<GameObject> actual = client.executeQuery(new FileSelect().addCondition(condition));

			assertEquals(expected, actual);
			assertArrayEquals(originalContent, Files.readAllBytes(databasePath()));
		}
	}

	protected static Stream<Arguments> domainConditions() {
		return Stream.of(
				Arguments.of("enum equality",
						Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY), OBJECTS.subList(0, 3)),
				Arguments.of("enum inequality",
						Condition.valueDifferentFrom(GameObjectField.TYPE, GameObjectType.ENEMY), OBJECTS.subList(3, 4)),
				Arguments.of("string equality",
						Condition.ofValue(GameObjectField.NAME, "Potion"), List.of(OBJECTS.getLast())),
				Arguments.of("boolean equality",
						Condition.ofValue(GameObjectField.COLLIDABLE, false), List.of(OBJECTS.get(2))),
				Arguments.of("numeric equality",
						Condition.ofValue(GameObjectField.WIDTH, 24.0), List.of(OBJECTS.get(1))),
				Arguments.of("strictly less than excludes the boundary",
						Condition.valueLessThan(GameObjectField.WIDTH, 24.0, false), OBJECTS.subList(2, 4)),
				Arguments.of("less than or equal includes the boundary",
						Condition.valueLessThan(GameObjectField.WIDTH, 24.0, true), OBJECTS.subList(1, 4)),
				Arguments.of("strictly greater than excludes the boundary",
						Condition.valueGreaterThan(GameObjectField.WIDTH, 24.0, false), List.of(OBJECTS.getFirst())),
				Arguments.of("greater than or equal includes the boundary",
						Condition.valueGreaterThan(GameObjectField.WIDTH, 24.0, true), OBJECTS.subList(0, 2))
		);
	}

	@Test
	void selectsOnlyObjectsMatchingEveryCondition() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			List<GameObject> actual = client.executeQuery(new FileSelect()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY))
					.addCondition(Condition.ofValue(GameObjectField.COLLIDABLE, true)));

			assertEquals(OBJECTS.subList(0, 2), actual);
		}
	}

	@Test
	void returnsAnEmptyQueryResultWhenNothingMatches() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			List<GameObject> actual = client.executeQuery(new FileSelect()
					.addCondition(Condition.ofValue(GameObjectField.ID, "missing_identifier")));

			assertTrue(actual.isEmpty());
			assertEquals(OBJECTS, client.gameObjects());
		}
	}

	@Test
	void queriesAnEmptyDatabase() throws Exception {
		try(FileDatabaseClient client = clientWith(List.of())) {
			assertTrue(client.executeQuery(new FileSelect()).isEmpty());
		}
	}

	@Test
	void reportsAMissingFileDuringQueryExecution() {
		Path database = temporaryDirectory.resolve("missing-query.csv");

		try(FileDatabaseClient client = FileDatabaseClient.from(database.toString(), delimiter())) {
			FileClientException failure = assertThrows(FileClientException.class,
					() -> client.executeQuery(new FileSelect()));

			assertInstanceOf(FileNotFoundException.class, failure.getCause());
			assertFalse(Files.exists(database));
		}
	}

	@Test
	void deletesMatchingRowsAndPersistsTheSurvivors() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			client.executeUpdate(new FileDelete()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)));

			assertEquals(List.of(OBJECTS.getLast()), client.gameObjects());
		}

		try(FileDatabaseClient reopened = FileDatabaseClient.from(databasePath().toString(), delimiter())) {
			assertEquals(List.of(OBJECTS.getLast()), reopened.gameObjects());
		}
	}

	@Test
	void deletionUsesTheSameAndConditionsAsSelection() throws Exception {
		Condition enemy = Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY);
		Condition collidable = Condition.ofValue(GameObjectField.COLLIDABLE, true);

		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			List<GameObject> selected = client.executeQuery(new FileSelect()
					.addCondition(enemy).addCondition(collidable));
			assertEquals(OBJECTS.subList(0, 2), selected);

			client.executeUpdate(new FileDelete().addCondition(enemy).addCondition(collidable));

			assertEquals(OBJECTS.subList(2, 4), client.gameObjects(),
					"Objects matching only one condition must survive an AND deletion");
		}
	}

	@Test
	void preservesAllRowsWhenTheDeleteConditionDoesNotMatch() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			client.executeUpdate(new FileDelete()
					.addCondition(Condition.ofValue(GameObjectField.ID, "missing_identifier")));

			assertEquals(OBJECTS, client.gameObjects());
		}
	}

	@Test
	void deletionWithoutConditionsLeavesTheDatabaseUnchanged() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			client.executeUpdate(new FileDelete());

			assertEquals(OBJECTS, client.gameObjects());
		}
	}

	@Test
	void removesAllRowsWhenEveryObjectMatches() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			client.executeUpdate(new FileDelete()
					.addCondition(Condition.valueGreaterThan(GameObjectField.WIDTH, 0.0, false)));

			assertTrue(client.gameObjects().isEmpty());
			assertEquals(0L, Files.size(databasePath()), "The old file contents must be truncated");
		}
	}

	@Test
	void deletesFromAnEmptyDatabase() throws Exception {
		try(FileDatabaseClient client = clientWith(List.of())) {
			client.executeUpdate(new FileDelete()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)));

			assertTrue(client.gameObjects().isEmpty());
		}
	}

	@Test
	void repeatedDeletionDoesNotRemoveUnmatchedObjects() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			FileDelete deletion = new FileDelete()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY));

			client.executeUpdate(deletion);
			client.executeUpdate(deletion);

			assertEquals(List.of(OBJECTS.getLast()), client.gameObjects());
		}
	}

	@Test
	void doesNotRewriteTheFileIfAnUpdateFails() throws Exception {
		try(FileDatabaseClient client = clientWith(OBJECTS)) {
			byte[] originalContent = Files.readAllBytes(databasePath());
			IllegalStateException updateFailure = new IllegalStateException("Cannot operate update");
			NonRelationalUpdate failingUpdate = new NonRelationalUpdate() {
				@Override
				public List<GameObject> operate(List<GameObject> currentContent) {
					throw updateFailure;
				}

				@Override
				public List<?> params() {
					return List.of();
				}
			};

			assertSame(updateFailure, assertThrows(IllegalStateException.class,
					() -> client.executeUpdate(failingUpdate)));
			assertArrayEquals(originalContent, Files.readAllBytes(databasePath()));
		}
	}
}
