package reivajh06.kata6.ports;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectField;
import reivajh06.kata6.domain.model.GameObjectType;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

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

    protected abstract DatabaseClient clientWith(List<GameObject> objects) throws Exception;

    @Test
    protected void readsAllDomainFieldsThroughTheCommonPort() throws Exception {
        DatabaseClient client = clientWith(OBJECTS);

        List<GameObject> actual = client.gameObjects();

        assertEquals(OBJECTS.size(), actual.size(), "Every stored row must be returned once");
        assertEquals(new HashSet<>(OBJECTS), new HashSet<>(actual),
                "Identifiers, names, enums, textures, dimensions and booleans must match");
    }

    @Test
    protected void returnsAnEmptyListForAnExistingEmptyStore() throws Exception {
        DatabaseClient client = clientWith(List.of());

        assertTrue(client.gameObjects().isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("portConditions")
    protected void filtersThroughTheCommonPort(String description, List<Condition> conditions,
                                               List<GameObject> expected) throws Exception {
        DatabaseClient client = clientWith(OBJECTS);

        List<GameObject> actual = client.gameObjectsBy(conditions);

        assertEquals(expected.size(), actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    protected static Stream<Arguments> portConditions() {
        return Stream.of(
                Arguments.of("no conditions returns everything", List.of(), OBJECTS),
                Arguments.of("equal enum",
                        List.of(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY)),
                        OBJECTS.subList(0, 3)),
                Arguments.of("different enum",
                        List.of(Condition.valueDifferentFrom(GameObjectField.TYPE, GameObjectType.ENEMY)),
                        OBJECTS.subList(3, 4)),
                Arguments.of("equal boolean",
                        List.of(Condition.ofValue(GameObjectField.COLLIDABLE, false)),
                        List.of(OBJECTS.get(2))),
                Arguments.of("range on one field",
                        List.of(Condition.valueGreaterThan(GameObjectField.WIDTH, 16.0, true),
                                Condition.valueLessThan(GameObjectField.WIDTH, 32.5, false)),
                        OBJECTS.subList(1, 3)),
                Arguments.of("conditions on different fields",
                        List.of(Condition.ofValue(GameObjectField.TYPE, GameObjectType.ENEMY),
                                Condition.valueGreaterThan(GameObjectField.HEIGHT, 40.0, true)),
                        OBJECTS.subList(0, 2)),
                Arguments.of("sql text as a value is data",
                        List.of(Condition.ofValue(GameObjectField.NAME, "' OR 1=1 --")),
                        List.of())
        );
    }
}
