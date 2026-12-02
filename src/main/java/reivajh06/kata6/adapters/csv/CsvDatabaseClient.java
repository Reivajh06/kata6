package reivajh06.kata6.adapters.csv;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.NonRelationalQuery;
import reivajh06.kata6.ports.NonRelationalUpdate;

import java.io.File;
import java.util.List;

public class CsvDatabaseClient implements DatabaseClient<NonRelationalUpdate, NonRelationalQuery> {

	public static CsvDatabaseClient from(String filepath) {
		return new CsvDatabaseClient(filepath);
	}

	private final File source;

	private CsvDatabaseClient(String filepath) {
		this.source = new File(filepath);
	}

	@Override
	public List<GameObject> gameObjects() {
		return List.of();
	}

	@Override
	public void executeUpdate(NonRelationalUpdate update) {
	}

	@Override
	public <R> List<R> executeQuery(NonRelationalQuery query) {
		return List.of();
	}

	@Override
	public void close() {
	}
}
