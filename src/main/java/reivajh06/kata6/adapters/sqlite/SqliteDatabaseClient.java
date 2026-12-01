package reivajh06.kata6.adapters.sqlite;

import reivajh06.kata6.adapters.sqlite.queries.InsertSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.adapters.sqlite.queries.SQLSentence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteDatabaseClient implements DatabaseClient {

	private static final String JDBC_TAG = "jdbc:sqlite:";

	private final String databasePath;

	public SqliteDatabaseClient(String databasePath) {
		this.databasePath = databasePath;
	}

	public <R> List<R> execute(SQLSentence<R> sentence) {
		try(Connection connection = DriverManager.getConnection(JDBC_TAG + databasePath)) {
			try(Statement statement = createStatement(sentence, connection)) {

				if(statement instanceof PreparedStatement) ((PreparedStatement) statement).execute();
				else statement.execute(sentence.content());

				return getStatementResult(sentence, statement);
			}
		} catch(SQLException e) {
			throw new RuntimeException("Error while executing sentence: %s".formatted(sentence), e);
		}
	}

	private static <R> List<R> getStatementResult(SQLSentence<R> sentence, Statement statement) throws SQLException {
		try(ResultSet resultsPointer = statement.getResultSet()) {
			List<R> resultsList = new ArrayList<>();

			while(resultsPointer != null && resultsPointer.next()) {
				resultsList.add(sentence.map(resultsPointer));
			}
			return resultsList;
		}
	}

	private <R> Statement createStatement(SQLSentence<R> sentence, Connection connection) throws SQLException {
		if(sentence.params().isEmpty()) return connection.createStatement();

		PreparedStatement statement = connection.prepareStatement(sentence.content());
		for(int i = 0; i < sentence.params().size(); i++) {
			statement.setObject(i + 1, sentence.params().get(i));
		}

		return statement;
	}

	@Override
	public List<GameObject> gameObjects() {
		return List.of();
	}

	@Override
	public void insertGameObject(GameObject gameObject) {
		execute(new InsertSentence()
				.identifier(gameObject.id())
				.name(gameObject.name())
				.texture(gameObject.texture())
				.type(gameObject.type())
				.width(gameObject.width())
				.height(gameObject.height())
				.collidable(gameObject.collidable())
		);
	}
}
