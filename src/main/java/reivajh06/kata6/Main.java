package reivajh06.kata6;

import reivajh06.kata6.adapters.file.FileDatabaseClient;
import reivajh06.kata6.adapters.file.updates.FileInsert;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.NonRelationalQuery;
import reivajh06.kata6.ports.NonRelationalUpdate;

public class Main {

	public static void main(String[] args) throws Exception {
		DatabaseClient<NonRelationalUpdate, NonRelationalQuery> databaseClient = FileDatabaseClient.from(
				"src/main/resources/file_database.csv",
				";"
		);

		System.out.println(databaseClient.gameObjects());
		databaseClient.executeUpdate(new FileInsert().add(new GameObject(
				"id1",
				"temp",
				GameObjectType.ITEM,
				"resources/temp",
				20,
				30,
				true
		)));

		databaseClient.close();
	}
}
