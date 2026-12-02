package reivajh06.kata6.ports;

import reivajh06.kata6.domain.model.GameObject;

import java.util.List;

public interface DatabaseClient<U, Q> extends AutoCloseable {

	List<GameObject> gameObjects();

	void executeUpdate(U update);

	<R> List<R> executeQuery(Q query);

}
