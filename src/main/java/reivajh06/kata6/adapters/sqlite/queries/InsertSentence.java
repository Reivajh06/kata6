package reivajh06.kata6.adapters.sqlite.queries;

import reivajh06.kata6.domain.model.GameObjectType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InsertSentence implements SQLSentence<Void> {

	private final Map<String, Object> params;

	public InsertSentence() {
		this.params = new HashMap<>();
	}

	public InsertSentence identifier(String identifier) {
		params.put("identifier", identifier);
		return this;
	}

	public InsertSentence name(String name) {
		params.put("name", name);
		return this;
	}

	public InsertSentence type(GameObjectType type) {
		params.put("type", type.name());
		return this;
	}

	public InsertSentence texture(String texture) {
		params.put("texture", texture);
		return this;
	}

	public InsertSentence width(double width) {
		params.put("width", width);
		return this;
	}

	public InsertSentence height(double height) {
		params.put("height", height);
		return this;
	}

	public InsertSentence collidable(boolean isCollidable) {
		params.put("collidable", isCollidable ? 1 : 0);
		return this;
	}

	@Override
	public List<?> params() {
		return List.of(
				params.get("identifier"),
				params.get("name"),
				params.get("type"),
				params.get("texture"),
				params.get("width"),
				params.get("height"),
				params.get("collidable")
		);
	}

	@Override
	public String content() {
		return "INSERT INTO game_objects (identifier, name, type, texture, width, height, collidable) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?)";
	}

	@Override
	public Void map(ResultSet resultPointer) throws SQLException {
		return null;
	}
}
