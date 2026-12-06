package reivajh06.kata6.adapters.relational.sql;

import reivajh06.kata6.adapters.relational.RelationalQuery;
import reivajh06.kata6.adapters.relational.RelationalSentence;
import reivajh06.kata6.adapters.relational.RelationalUpdate;
import reivajh06.kata6.adapters.relational.sql.sqlite.queries.SqlSelect;
import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlDatabaseClient implements DatabaseClient {

	public static SqlDatabaseClient connectTo(String databasePath, Dialect tag) {
		return new SqlDatabaseClient(databasePath, tag);
	}

	private final String databasePath;
	private final Dialect dialect;
	private boolean onAutocommit;
	private final Connection connection;

	private SqlDatabaseClient(String databasePath, Dialect dialect) {
		this.databasePath = databasePath;
		this.dialect = dialect;
		onAutocommit = false;

		try {
			connection = DriverManager.getConnection(dialect.tag() + databasePath);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public void enableAutocommit() {
		onAutocommit = true;
	}

	public void disableAutocommit() {
		onAutocommit = false;
	}

	public boolean isOnAutocommit() {
		return onAutocommit;
	}

	public String databasePath() {
		return databasePath;
	}

	public Dialect dialect() {
		return dialect;
	}

	public void executeUpdate(RelationalUpdate update) {
		execute(update);
	}

	public <R> List<R> executeQuery(RelationalQuery query) {
		return execute(query);
	}

	private <R> List<R> execute(RelationalSentence sentence) {
		try(Statement statement = createStatement(sentence, connection)) {

			if(statement instanceof PreparedStatement) ((PreparedStatement) statement).execute();
			else statement.execute(sentence.content());

			if(onAutocommit) connection.commit();

			return sentence instanceof RelationalQuery ?
					getStatementResult((RelationalQuery) sentence, statement)
					: null;

		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}


	private <R> List<R> getStatementResult(RelationalQuery sentence, Statement statement) throws SQLException {
		try(ResultSet resultsPointer = statement.getResultSet()) {
			List<R> resultsList = new ArrayList<>();

			while(resultsPointer != null && resultsPointer.next()) {
				resultsList.add((R) sentence.mapper().map(resultsPointer));
			}
			return resultsList;
		}
	}

	private <R> Statement createStatement(RelationalSentence sentence, Connection connection) throws SQLException {
		if(sentence.params().isEmpty()) return connection.createStatement();

		PreparedStatement statement = connection.prepareStatement(sentence.content());
		for(int i = 0; i < sentence.params().size(); i++) {
			statement.setObject(i + 1, sentence.params().get(i));
		}

		return statement;
	}

	@Override
	public List<GameObject> gameObjects() {
		return executeQuery(new SqlSelect());
	}

	@Override
	public List<GameObject> gameObjectsBy(List<Condition> conditions) {
		SqlSelect select = new SqlSelect();
		conditions.forEach(select::addCondition);

		return executeQuery(select);
	}

	@Override
	public void close() throws Exception {
		connection.close();
	}
}