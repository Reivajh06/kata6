package reivajh06.kata6.adapters.in_memory;

import org.junit.jupiter.api.Test;
import reivajh06.kata6.adapters.non_relational.in_memory.InMemoryDatabase;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.DatabaseClient;
import reivajh06.kata6.ports.DatabaseClientContractTest;

import java.util.ArrayList;
import java.util.Arrays;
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

	@Test
	void changingTheSourceListAfterCreationDoesNotChangeTheStoredObjects() {
		List<GameObject> source = new ArrayList<>(OBJECTS.subList(0, 2));
		DatabaseClient client = clientWith(source);

		source.add(OBJECTS.get(3));
		source.remove(0);

		assertEquals(OBJECTS.subList(0, 2), client.gameObjects());
	}

	@Test
	void dropsNullObjectsAndKeepsTheRest() {
		DatabaseClient client = clientWith(Arrays.asList(OBJECTS.get(0), null, OBJECTS.get(3), null));

		assertEquals(List.of(OBJECTS.get(0), OBJECTS.get(3)), client.gameObjects());
	}
}
