package reivajh06.kata6;

import reivajh06.kata6.adapters.sqlite.SqliteDatabaseClient;
import reivajh06.kata6.adapters.sqlite.queries.SelectSentence;
import reivajh06.kata6.adapters.sqlite.updates.InsertSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;

import java.util.List;

public class Main {

	public static void main(String[] args) {
		DatabaseClient databaseClient = new SqliteDatabaseClient("src/main/resources/game_objects.db");
		GameObject gameObject = new GameObject(
				"temp_1",
				"test",
				GameObjectType.ENEMY,
				"/resources/test",
				20,
				20,
				false
		);

		InsertSentence insertSentence = InsertSentence.ofGameObject(gameObject);
		SelectSentence selectSentence = new SelectSentence();

		//databaseClient.executeUpdate(insertSentence);
		List<GameObject> gameObjects = databaseClient.executeQuery(selectSentence);
		System.out.println(gameObjects.size());
	}
}
