package reivajh06.kata6.adapters.non_relational.in_memory;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryDatabase implements DatabaseClient {

	private final List<GameObject> content;

	public InMemoryDatabase(List<GameObject> content) {
		this.content = content.stream()
				.filter(Objects::nonNull)
				.toList();
	}

	@Override
	public List<GameObject> gameObjects() {
		return new ArrayList<>(content);
	}

	@Override
	public void close() throws Exception {
	}
}
