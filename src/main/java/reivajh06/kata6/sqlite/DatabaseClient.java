package reivajh06.kata6.sqlite;

import reivajh06.kata6.sqlite.queries.SQLSentence;

public class DatabaseClient {

	private static final String JDBC_TAG = "jdbc:sqlite:";

	private final String databasePath;

	public DatabaseClient(String databasePath) {
		this.databasePath = databasePath;
	}

	public <R> R execute(SQLSentence<R> query) {
		return null;
	}
}
