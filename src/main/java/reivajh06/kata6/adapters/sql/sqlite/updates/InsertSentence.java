package reivajh06.kata6.adapters.sql.sqlite.updates;

import reivajh06.kata6.adapters.sql.SqlSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.RelationalUpdate;

import java.util.List;

public class InsertSentence extends SqlSentence<Void> implements RelationalUpdate {

	public static InsertSentence ofGameObject(GameObject gameObject) {
		return new InsertSentence()
				.identifier(gameObject.id())
				.name(gameObject.name())
				.type(gameObject.type())
				.texture(gameObject.texture())
				.width(gameObject.width())
				.height(gameObject.height())
				.collidable(gameObject.collidable());
	}

	public InsertSentence identifier(String identifier) {
		addParam("identifier", identifier);
		return this;
	}

	public InsertSentence name(String name) {
		addParam("name", name);
		return this;
	}

	public InsertSentence type(GameObjectType type) {
		addParam("type", type.name());
		return this;
	}

	public InsertSentence texture(String texture) {
		addParam("texture", texture);
		return this;
	}

	public InsertSentence width(double width) {
		addParam("width", width);
		return this;
	}

	public InsertSentence height(double height) {
		addParam("height", height);
		return this;
	}

	public InsertSentence collidable(boolean isCollidable) {
		addParam("collidable", isCollidable ? 1 : 0);
		return this;
	}

	@Override
	public List<?> params() {
		return List.of(
				getParam("identifier"),
				getParam("name"),
				getParam("type"),
				getParam("texture"),
				getParam("width"),
				getParam("height"),
				getParam("collidable")
		);
	}

	@Override
	public String content() {
		return "INSERT INTO game_objects (identifier, name, type, texture, width, height, collidable) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?)";
	}
}
