package reivajh06.kata6;

import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.adapters.non_relational.file.FileClientException;
import reivajh06.kata6.adapters.non_relational.file.FileDatabaseClient;
import reivajh06.kata6.adapters.non_relational.file.queries.FileSelect;
import reivajh06.kata6.adapters.non_relational.file.updates.FileDelete;
import reivajh06.kata6.adapters.non_relational.file.updates.FileInsert;
import reivajh06.kata6.adapters.non_relational.in_memory.InMemoryDatabase;
import reivajh06.kata6.adapters.relational.sql.Dialect;
import reivajh06.kata6.adapters.relational.sql.SqlDatabaseClient;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectField;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class Main {

	public static void main(String[] args) throws Exception {
		try(DatabaseClient sqliteDatabase = SqlDatabaseClient.connectTo(
				"src/main/resources/game_objects.db",
				Dialect.SQLITE
		);
			DatabaseClient csvDatabase = FileDatabaseClient.from(
					"src/main/resources/file_database.csv",
					";"
			);
			DatabaseClient textDatabase = FileDatabaseClient.from(
					"src/main/resources/file_database.text",
					":"
			)) {

			List<GameObject> sqliteObjects = sqliteDatabase.gameObjects();
			List<GameObject> csvObjects = csvDatabase.gameObjects();
			List<GameObject> textObjects = textDatabase.gameObjects();

			System.out.println("SQLite: %d game objects".formatted(sqliteObjects.size()));
			System.out.println("CSV: %d game objects".formatted(csvObjects.size()));
			System.out.println("Text: %d game objects".formatted(textObjects.size()));

			System.out.println("SQLite and CSV match: %s".formatted(compare(sqliteObjects, csvObjects)));
			System.out.println("SQLite and text match: %s".formatted(compare(sqliteObjects, textObjects)));
			System.out.println("CSV and text match: %s".formatted(compare(csvObjects, textObjects)));

			try(DatabaseClient memoryDatabase = new InMemoryDatabase(sqliteObjects)) {
				List<GameObject> memoryObjects = memoryDatabase.gameObjects();
				System.out.println("Memory (loaded from SQLite): %d game objects".formatted(memoryObjects.size()));
				System.out.println("SQLite and memory match: %s".formatted(compare(sqliteObjects, memoryObjects)));

				List<Condition> smallCollidables = List.of(
						Condition.ofValue(GameObjectField.COLLIDABLE, true),
						Condition.valueLessThan(GameObjectField.WIDTH, 32.0, false)
				);
				List<GameObject> sqliteSmallCollidables = sqliteDatabase.gameObjectsBy(smallCollidables);
				List<GameObject> memorySmallCollidables = memoryDatabase.gameObjectsBy(smallCollidables);

				System.out.println("SQLite collidables narrower than 32: %d".formatted(sqliteSmallCollidables.size()));
				System.out.println("Memory collidables narrower than 32: %d".formatted(memorySmallCollidables.size()));
				System.out.println("SQLite and memory filtered results match: %s".formatted(
						compare(sqliteSmallCollidables, memorySmallCollidables)));
			}

			List<Condition> wideEnemies = List.of(
					Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY),
					Condition.valueGreaterThan(GameObjectField.WIDTH, 30.0, true)
			);
			List<GameObject> sqliteWideEnemies = sqliteDatabase.gameObjectsBy(wideEnemies);
			List<GameObject> csvWideEnemies = csvDatabase.gameObjectsBy(wideEnemies);
			List<GameObject> textWideEnemies = textDatabase.gameObjectsBy(wideEnemies);

			System.out.println("SQLite enemies with width >= 30: %s".formatted(identifiers(sqliteWideEnemies)));
			System.out.println("CSV enemies with width >= 30: %s".formatted(identifiers(csvWideEnemies)));
			System.out.println("Text enemies with width >= 30: %s".formatted(identifiers(textWideEnemies)));
			System.out.println("Filtered results match: %s".formatted(
					compare(sqliteWideEnemies, csvWideEnemies) && compare(sqliteWideEnemies, textWideEnemies)));

		}

		demonstrateFileDatabases();
	}

	private static void demonstrateFileDatabases() throws Exception {
		Path sampleDirectory = Files.createTempDirectory("kata6-file-samples-");
		Path csvSample = sampleDirectory.resolve("sample.csv");
		Path textSample = sampleDirectory.resolve("sample.text");

		try {
			demonstrateFileDatabase(csvSample, ";", "CSV");
			demonstrateFileDatabase(textSample, ":", "Text");

			try(DatabaseClient missingDatabase = FileDatabaseClient.from(
					sampleDirectory.resolve("missing.csv").toString(), ";")) {
				missingDatabase.gameObjects();
			} catch(FileClientException expected) {
				System.out.println("Expected missing-file error: " + expected.getMessage());
			}
		} finally {
			Files.deleteIfExists(csvSample);
			Files.deleteIfExists(textSample);
			Files.deleteIfExists(sampleDirectory);
		}
	}

	private static void demonstrateFileDatabase(Path databasePath, String delimiter, String label) throws Exception {
		Files.createFile(databasePath);
		List<GameObject> sampleObjects = List.of(
				new GameObject("demo_slime", "Demo Slime", GameObjectType.ENEMY,
						"sprites/slime.png", 16, 16, true),
				new GameObject("demo_skeleton", "Demo Skeleton", GameObjectType.ENEMY,
						"sprites/skeleton.png", 32, 48, true),
				new GameObject("demo_potion", "Demo Potion", GameObjectType.ITEM,
						"sprites/potion.png", 8, 12, false)
		);

		try(FileDatabaseClient database =
				FileDatabaseClient.from(databasePath.toString(), delimiter)) {
			database.executeUpdate(new FileInsert(sampleObjects));
			System.out.println("%s sample after insert: %s".formatted(label, identifiers(database.gameObjects())));

			List<GameObject> selected = database.executeQuery(new FileSelect()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY))
					.addCondition(Condition.valueLessThan(GameObjectField.WIDTH, 32.0, false)));
			System.out.println("%s enemies narrower than 32: %s".formatted(label, identifiers(selected)));

			database.executeUpdate(new FileDelete()
					.addCondition(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)));
			System.out.println("%s sample after deleting enemies: %s".formatted(label, identifiers(database.gameObjects())));
		}

		try(DatabaseClient reopened = FileDatabaseClient.from(databasePath.toString(), delimiter)) {
			System.out.println("%s sample after reopening: %s".formatted(label, identifiers(reopened.gameObjects())));
		}
	}

	private static List<String> identifiers(List<GameObject> gameObjects) {
		return gameObjects.stream().map(GameObject::id).toList();
	}

	private static boolean compare(List<GameObject> first, List<GameObject> second) {
		return first.stream()
				.collect(Collectors.groupingBy(gameObject -> gameObject, Collectors.counting()))
				.equals(second.stream()
						.collect(Collectors.groupingBy(gameObject -> gameObject, Collectors.counting())));
	}
}
