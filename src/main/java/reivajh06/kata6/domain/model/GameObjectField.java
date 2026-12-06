package reivajh06.kata6.domain.model;

import java.util.function.Function;

public enum GameObjectField {

	ID(String.class, GameObject::id),
	NAME(String.class, GameObject::name),
	TYPE(GameObjectType.class, GameObject::type),
	TEXTURE(String.class, GameObject::texture),
	WIDTH(Double.class, GameObject::width),
	HEIGHT(Double.class, GameObject::height),
	COLLIDABLE(Boolean.class, GameObject::collidable);

	private final Class<?> type;
	private final Function<GameObject, ?> accessor;

	GameObjectField(Class<?> type, Function<GameObject, ?> accessor) {
		this.type = type;
		this.accessor = accessor;
	}

	public Class<?> type() {
		return type;
	}

	public Object valueOf(GameObject gameObject) {
		return accessor.apply(gameObject);
	}
}
