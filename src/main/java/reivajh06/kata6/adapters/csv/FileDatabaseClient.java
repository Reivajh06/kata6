package reivajh06.kata6.adapters.csv;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.NonRelationalQuery;
import reivajh06.kata6.ports.NonRelationalUpdate;

import java.io.File;
import java.util.List;

public class FileDatabaseClient implements DatabaseClient<NonRelationalUpdate, NonRelationalQuery> {

	public static FileDatabaseClient from(String filepath, String delimiter) {
		return new FileDatabaseClient(filepath, delimiter);
	}

	private final File source;
	private final String delimiter;

	private FileDatabaseClient(String filepath, String delimiter) {
		this.source = new File(filepath);
		this.delimiter = delimiter;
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
