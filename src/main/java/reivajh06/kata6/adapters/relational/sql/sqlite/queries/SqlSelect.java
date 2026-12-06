package reivajh06.kata6.adapters.relational.sql.sqlite.queries;

import reivajh06.kata6.adapters.relational.sql.ResultMapper;
import reivajh06.kata6.adapters.relational.sql.SqlSentence;
import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectField;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.adapters.relational.RelationalQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SqlSelect extends SqlSentence<GameObject> implements RelationalQuery{

	private final List<Condition> conditions;

	public SqlSelect() {
		this.conditions = new ArrayList<>();
	}

	public SqlSelect addCondition(Condition condition) {
		conditions.add(condition);
		return this;
	}

	@Override
	public ResultMapper<GameObject> mapper() {
		return r -> new GameObject(
				r.getString("IDENTIFIER"),
				r.getString("NAME"),
				GameObjectType.valueOf(r.getString("TYPE")),
				r.getString("TEXTURE"),
				r.getDouble("WIDTH"),
				r.getDouble("HEIGHT"),
				r.getBoolean("COLLIDABLE")
		);
	}

	@Override
	public String content() {
		List<String> clauses = new ArrayList<>();

		params.keySet().forEach(column -> clauses.add(column + " = ?"));
		conditions.forEach(c -> clauses.add(columnOf(c.field()) + " " + operatorOf(c.operator()) + " ?"));

		return "SELECT * FROM game_objects %s".formatted(
				!clauses.isEmpty() ?
						"WHERE " + String.join(" AND ", clauses)
						: ""
		);
	}

	@Override
	public List<?> params() {
		return Stream.concat(
				params.values().stream(),
				conditions.stream().map(c -> sqlValueOf(c.value()))
		).toList();
	}

	private static String columnOf(GameObjectField field) {
		return switch(field) {
			case ID -> "identifier";
			case NAME -> "name";
			case TYPE -> "type";
			case TEXTURE -> "texture";
			case WIDTH -> "width";
			case HEIGHT -> "height";
			case COLLIDABLE -> "collidable";
		};
	}

	private static String operatorOf(Condition.Operator operator) {
		return switch(operator) {
			case EQUALS -> "=";
			case DIFFERENT -> "<>";
			case LESS_THAN -> "<";
			case LESS_OR_EQUAL -> "<=";
			case GREATER_THAN -> ">";
			case GREATER_OR_EQUAL -> ">=";
		};
	}

	private static Object sqlValueOf(Object value) {
		if(value instanceof GameObjectType type) return type.name();
		if(value instanceof Boolean isTrue) return isTrue ? 1 : 0;

		return value;
	}
}
