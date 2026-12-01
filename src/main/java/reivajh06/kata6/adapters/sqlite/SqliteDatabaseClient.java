package reivajh06.kata6.adapters.sqlite;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.QuerySentence;
import reivajh06.kata6.ports.Sentence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteDatabaseClient implements DatabaseClient {

	private static final String JDBC_TAG = "jdbc:sqlite:";

	private final String databasePath;

	public SqliteDatabaseClient(String databasePath) {
		this.databasePath = databasePath;
	}

	@Override
	public void executeUpdate(Sentence updateSentence) {
		execute(updateSentence);
	}

	@Override
	public <R> List<R> executeQuery(QuerySentence<R> querySentence) {
		return execute(querySentence);
	}

	public <R> List<R> execute(Sentence sentence) {
		try(Connection connection = DriverManager.getConnection(JDBC_TAG + databasePath)) {
			try(Statement statement = createStatement(sentence, connection)) {

				if(statement instanceof PreparedStatement) ((PreparedStatement) statement).execute();
				else statement.execute(sentence.content());

				return sentence instanceof QuerySentence ?
						getStatementResult((QuerySentence<R>) sentence, statement)
						: null;
			}
		} catch(SQLException e) {
			throw new RuntimeException("Error while executing sentence: %s".formatted(sentence), e);
		}
	}

	private static <R> List<R> getStatementResult(QuerySentence<R> sentence, Statement statement) throws SQLException {
		try(ResultSet resultsPointer = statement.getResultSet()) {
			List<R> resultsList = new ArrayList<>();

			while(resultsPointer != null && resultsPointer.next()) {
				resultsList.add(sentence.mapper().map(resultsPointer));
			}
			return resultsList;
		}
	}

	private <R> Statement createStatement(Sentence sentence, Connection connection) throws SQLException {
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
}
