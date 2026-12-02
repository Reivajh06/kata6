package reivajh06.kata6;

import reivajh06.kata6.adapters.Dialect;
import reivajh06.kata6.adapters.SqlDatabaseClient;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;

public class Main {

	public static void main(String[] args) throws Exception {
		DatabaseClient databaseClient = SqlDatabaseClient.connectTo("src/main/resources/game_objects.db", Dialect.SQLITE);
		GameObject gameObject = new GameObject(
				"temp_1",
				"test",
				GameObjectType.ENEMY,
				"/resources/test",
				20,
				20,
				false
		);

		System.out.println(databaseClient.gameObjects());
		databaseClient.close();
	}
}
