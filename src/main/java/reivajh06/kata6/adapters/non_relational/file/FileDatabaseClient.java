package reivajh06.kata6.adapters.non_relational.file;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.adapters.non_relational.NonRelationalQuery;
import reivajh06.kata6.adapters.non_relational.NonRelationalUpdate;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class FileDatabaseClient implements DatabaseClient {

	public static FileDatabaseClient from(String filepath, String delimiter) {
		return new FileDatabaseClient(filepath, delimiter);
	}

	private final File source;
	private final String delimiter;
	private final FileParser parser;

	private FileDatabaseClient(String filepath, String delimiter) {
		this.source = new File(filepath);
		this.delimiter = delimiter;
		parser = new FileParser(delimiter);
	}

	public String delimiter() {
		return delimiter;
	}

	private List<GameObject> readDatabase() {
		List<GameObject> content = new ArrayList<>();

		try(BufferedReader reader = new BufferedReader(new FileReader(source))) {
				String line = reader.readLine();

				while(line != null) {
					if(!line.isEmpty()) content.add(parser.deserialize(line));

					line = reader.readLine();
				}

		} catch (FileNotFoundException e) {
			throw new FileClientException("File located in %s is not found".formatted(source.toString()), e);

		} catch (IOException e) {
			throw new FileClientException("Error while trying to read file located in %s".formatted(source.toString()), e);
		}

		return content;
	}

	private void writeToDatabase(List<GameObject> gameObjects) {
		try(BufferedWriter writer = new BufferedWriter(new FileWriter(source))) {
			for(GameObject gameObject : gameObjects) {
				writer.write(parser.serialize(gameObject));
				writer.newLine();
				writer.flush();
			}

		} catch (IOException e) {
			throw new FileClientException("Error while writing to the database located in %s".formatted(source.toString()), e);
        }
    }

	@Override
	public List<GameObject> gameObjects() {
		return readDatabase();
    }

	public void executeUpdate(NonRelationalUpdate update) {
		List<GameObject> result = update.operate(readDatabase());

		writeToDatabase(result);
	}

	public <R> List<R> executeQuery(NonRelationalQuery query) {
		return (List<R>) query.operate(readDatabase());
	}

	@Override
	public void close() {
	}
}
