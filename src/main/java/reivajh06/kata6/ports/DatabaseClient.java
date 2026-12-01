package reivajh06.kata6.ports;

import reivajh06.kata6.domain.model.GameObject;

import java.util.List;

public interface DatabaseClient {

	List<GameObject> gameObjects();

	void executeUpdate(Sentence updateSentence);

	<R> List<R> executeQuery(QuerySentence<R> querySentence);
}
