package reivajh06.kata6;

import reivajh06.kata6.adapters.file.FileDatabaseClient;
import reivajh06.kata6.adapters.sql.Dialect;
import reivajh06.kata6.adapters.sql.SqlDatabaseClient;
import reivajh06.kata6.ports.*;

public class Main {

	public static void main(String[] args) throws Exception {
		DatabaseClient<NonRelationalUpdate, NonRelationalQuery> databaseClient = FileDatabaseClient.from(
				"src/main/java/resources/file_database.csv",
				";"
		);

		System.out.println(databaseClient.gameObjects());

		databaseClient.close();
	}
}
