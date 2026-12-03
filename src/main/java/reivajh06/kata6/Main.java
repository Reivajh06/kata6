package reivajh06.kata6;

import reivajh06.kata6.adapters.file.Condition;
import reivajh06.kata6.adapters.file.FileDatabaseClient;
import reivajh06.kata6.adapters.file.queries.FileSelect;
import reivajh06.kata6.adapters.sql.Dialect;
import reivajh06.kata6.adapters.sql.SqlDatabaseClient;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.NonRelationalQuery;
import reivajh06.kata6.ports.NonRelationalUpdate;

import java.util.List;
import java.util.stream.Collectors;

public class Main {

	public static void main(String[] args) throws Exception {
		try(DatabaseClient<?, ?> sqliteDatabase = SqlDatabaseClient.connectTo(
				"src/main/resources/game_objects.db",
				Dialect.SQLITE
		);
			DatabaseClient<?, ?> csvDatabase = FileDatabaseClient.from(
					"src/main/resources/file_database.csv",
					";"
			);
			DatabaseClient<?, ?> textDatabase = FileDatabaseClient.from(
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

			DatabaseClient<NonRelationalUpdate, NonRelationalQuery> testDatabase = FileDatabaseClient.from("src/main/resources/file_database.csv", ";");
			var result = testDatabase.executeQuery(new FileSelect().addCondition(Condition.ofValue(GameObject::type, GameObjectType.ENEMY)));
			System.out.println(result);
		}
	}

	private static boolean compare(List<GameObject> first, List<GameObject> second) {
		return first.stream()
				.collect(Collectors.groupingBy(gameObject -> gameObject, Collectors.counting()))
				.equals(second.stream()
						.collect(Collectors.groupingBy(gameObject -> gameObject, Collectors.counting())));
	}
}
