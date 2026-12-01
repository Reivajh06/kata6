package reivajh06.kata6.ports;

import reivajh06.kata6.domain.model.GameObject;

import java.util.List;

public interface DatabaseClient {

	List<GameObject> gameObjects();

	void insertGameObject(GameObject gameObject);
}
