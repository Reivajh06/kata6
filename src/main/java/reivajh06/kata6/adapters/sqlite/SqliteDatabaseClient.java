package reivajh06.kata6.adapters.sqlite;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.adapters.sqlite.queries.SQLSentence;

import java.util.List;

public class SqliteDatabaseClient implements DatabaseClient {

	private static final String JDBC_TAG = "jdbc:sqlite:";

	private final String databasePath;

	public SqliteDatabaseClient(String databasePath) {
		this.databasePath = databasePath;
	}

	public <R> R execute(SQLSentence<R> query) {
		return null;
	}

	@Override
	public List<GameObject> gameObjects() {
		return List.of();
	}

	@Override
	public boolean insertGameObject(GameObject gameObject) {
		return false;
	}
}
