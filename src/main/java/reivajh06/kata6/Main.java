package reivajh06.kata6;

import reivajh06.kata6.adapters.sql.Dialect;
import reivajh06.kata6.adapters.sql.SqlDatabaseClient;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.RelationalQuery;
import reivajh06.kata6.ports.RelationalUpdate;

public class Main {

	public static void main(String[] args) throws Exception {
		DatabaseClient<RelationalUpdate, RelationalQuery> databaseClient = SqlDatabaseClient.connectTo("src/main/resources/game_objects.db", Dialect.SQLITE);
		System.out.println(databaseClient.gameObjects());
		databaseClient.close();
	}
}
