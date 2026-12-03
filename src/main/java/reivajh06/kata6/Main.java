package reivajh06.kata6;

import reivajh06.kata6.adapters.file.FileDatabaseClient;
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
		databaseClient.close();
	}
}
