package reivajh06.kata6.ports;

import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.domain.model.GameObject;

import java.util.List;

public interface DatabaseClient extends AutoCloseable {

	List<GameObject> gameObjects();

	default List<GameObject> gameObjectsBy(List<Condition> conditions) {
		return gameObjects().stream()
				.filter(g -> conditions.stream().allMatch(c -> c.isValid(g)))
				.toList();
	}
}
