package reivajh06.kata6;

import reivajh06.kata6.adapters.sqlite.SqliteDatabaseClient;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;

public class Main {

	public static void main(String[] args) {
		DatabaseClient databaseClient = new SqliteDatabaseClient("src/main/resources/game_objects.db");
		databaseClient.insertGameObject(new GameObject(
				"temp_1",
				"test",
				GameObjectType.ENEMY,
				"/resources/test",
				20,
				20,
				false
		));
	}
}
