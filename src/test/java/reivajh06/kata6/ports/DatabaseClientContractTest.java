package reivajh06.kata6.ports;

import org.junit.jupiter.api.Test;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Shared reading requirements for SQLite and any future file or memory adapter.
 * Each concrete test supplies its adapter, populated independently of its read method.
 */
public abstract class DatabaseClientContractTest {

    protected static final List<GameObject> OBJECTS = List.of(
            new GameObject("enemy_one", "Green Slime", GameObjectType.ENEMY,
                    "sprites/slime.png", 32.5, 48.25, true),
            new GameObject("enemy_two", "Skeleton", GameObjectType.ENEMY,
                    "sprites/skeleton.png", 24, 40, true),
            new GameObject("enemy_three", "Ghost", GameObjectType.ENEMY,
                    "sprites/ghost.png", 16, 20, false),
            new GameObject("item_one", "Potion", GameObjectType.ITEM,
                    "sprites/potion.png", 8, 12, true)
    );

    protected abstract DatabaseClient<?, ?> clientWith(List<GameObject> objects) throws Exception;

    @Test
    protected void readsAllDomainFieldsThroughTheCommonPort() throws Exception {
        DatabaseClient<?, ?> client = clientWith(OBJECTS);

        List<GameObject> actual = client.gameObjects();

        assertEquals(OBJECTS.size(), actual.size(), "Every stored row must be returned once");
        assertEquals(new HashSet<>(OBJECTS), new HashSet<>(actual),
                "Identifiers, names, enums, textures, dimensions and booleans must match");
    }

    @Test
    protected void returnsAnEmptyListForAnExistingEmptyStore() throws Exception {
        DatabaseClient<?, ?> client = clientWith(List.of());

        assertTrue(client.gameObjects().isEmpty());
    }
}
