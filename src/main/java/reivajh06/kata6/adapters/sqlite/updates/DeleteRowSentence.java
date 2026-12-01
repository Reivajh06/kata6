package reivajh06.kata6.adapters.sqlite.updates;

import reivajh06.kata6.adapters.sqlite.SqlSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.Sentence;

import java.util.List;
import java.util.stream.Stream;

public class DeleteRowSentence extends SqlSentence<Void> implements Sentence {

	public static DeleteRowSentence ofGameObject(GameObject gameObject) {
		return new DeleteRowSentence()
				.addConditionalValue("identifier", gameObject.id())
				.addConditionalValue("name", gameObject.name())
				.addConditionalValue("type", gameObject.type())
				.addConditionalValue("texture", gameObject.texture())
				.addConditionalValue("width", gameObject.width())
				.addConditionalValue("height", gameObject.height())
				.addConditionalValue("collidable", gameObject.collidable());
	}

	public DeleteRowSentence addConditionalValue(String paramName, Object value) {
		addParam(paramName, value);
		return this;
	}

	@Override
	public String content() {
		StringBuilder conditionBuilder = new StringBuilder();

		int paramCount = params().size();

		for(int i = 0; i < paramCount; i++) {
			if(i % 2 != 0) conditionBuilder.append("=");
			if(i >= 2 && i % 2 == 0) conditionBuilder.append(" and ");
			conditionBuilder.append("?");
		}

		return "DELETE FROM game_objects WHERE (%s)".formatted(conditionBuilder.toString());
	}

	@Override
	public List<?> params() {
		return params.entrySet().stream()
				.flatMap(e -> Stream.of(e.getKey(), e.getValue()))
				.toList();
	}
}
