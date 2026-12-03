package reivajh06.kata6.adapters.file;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.NonRelationalQuery;
import reivajh06.kata6.ports.NonRelationalUpdate;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileDatabaseClient implements DatabaseClient<NonRelationalUpdate, NonRelationalQuery> {

	public static FileDatabaseClient from(String filepath, String delimiter) {
		return new FileDatabaseClient(filepath, delimiter);
	}

	private final File source;
	private final String delimiter;
	private final FileWriter writer;
	private final FileParser parser;

	private FileDatabaseClient(String filepath, String delimiter) {
		this.source = new File(filepath);

		try {
			writer = new FileWriter(source, true);

		} catch (IOException e) {
			throw new FileClientException("File located in %s cannot be written or modified".formatted(filepath), e);
		}

		this.delimiter = delimiter;
		parser = new FileParser(delimiter);
	}

	private List<GameObject> readDatabase() {
		List<GameObject> content = new ArrayList<>();

		try(BufferedReader reader = new BufferedReader(new FileReader(source))) {
				String line = reader.readLine();

				while(line != null) {
					content.add(parser.parse(line));

					line = reader.readLine();
				}

		} catch (FileNotFoundException e) {
			throw new FileClientException("File located in %s is not found".formatted(source.toString()), e);

		} catch (IOException e) {
			throw new FileClientException("Error while trying to read file located in %s".formatted(source.toString()), e);
		}

		return content;
	}

	@Override
	public List<GameObject> gameObjects() {
		return readDatabase();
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
		try {
			writer.close();

		} catch (IOException e) {
			throw new FileClientException("Error while closing connection with file located in %s".formatted(source.toString()), e);
		}
	}
}
