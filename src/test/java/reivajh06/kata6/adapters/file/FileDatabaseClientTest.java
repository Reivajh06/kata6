package reivajh06.kata6.adapters.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import reivajh06.kata6.adapters.file.updates.FileInsert;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClientContractTest;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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

		try(FileDatabaseClient client = FileDatabaseClient.from(database.toString(), delimiter())) {
			List<GameObject> gameObjects = client.gameObjects();

			assertFalse(gameObjects.isEmpty());
			assertTrue(gameObjects.contains(new GameObject(
					"enemy_slime", "Green Slime", GameObjectType.ENEMY,
					"sprites/enemies/slime.png", 32, 32, true
			)));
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
}
