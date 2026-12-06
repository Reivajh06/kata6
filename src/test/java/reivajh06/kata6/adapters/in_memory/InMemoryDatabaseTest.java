package reivajh06.kata6.adapters.in_memory;

import org.junit.jupiter.api.Test;
import reivajh06.kata6.adapters.non_relational.in_memory.InMemoryDatabase;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.DatabaseClientContractTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryDatabaseTest extends DatabaseClientContractTest {

	@Override
	protected DatabaseClient clientWith(List<GameObject> objects) {
		return new InMemoryDatabase(objects);
	}

	@Test
	void changingAReturnedListDoesNotChangeTheStoredObjects() {
		DatabaseClient client = clientWith(OBJECTS);

		client.gameObjects().clear();

		assertEquals(OBJECTS, client.gameObjects());
	}

	@Test
	void returnsObjectsInInsertionOrder() {
		DatabaseClient client = clientWith(OBJECTS);

		assertEquals(OBJECTS, client.gameObjects());
	}

	@Test
	void canBeReadAfterClosing() throws Exception {
		DatabaseClient client = clientWith(OBJECTS);

		assertDoesNotThrow(client::close);
		assertEquals(OBJECTS, client.gameObjects());
	}
}
