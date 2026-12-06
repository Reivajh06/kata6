package reivajh06.kata6.adapters.non_relational.file.updates;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.adapters.non_relational.NonRelationalUpdate;

import java.util.ArrayList;
import java.util.List;

public class FileInsert implements NonRelationalUpdate {

    private final List<GameObject> gameObjects;

    public FileInsert(List<GameObject> gameObjects) {
        this.gameObjects = gameObjects;
    }

    public FileInsert() {
        this.gameObjects = new ArrayList<>();
    }

    public FileInsert add(GameObject gameObject) {
        gameObjects.add(gameObject);
        return this;
    }

    @Override
    public List<GameObject> operate(List<GameObject> currentContent) {
        currentContent.addAll(gameObjects);
        return currentContent;
    }

    @Override
    public List<?> params() {
        return List.of();
    }
}
