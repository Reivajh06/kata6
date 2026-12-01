package reivajh06.kata6.adapters.sqlite.updates;

import reivajh06.kata6.adapters.sqlite.GameObjectColumns;
import reivajh06.kata6.adapters.sqlite.SqlSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.Sentence;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class DeleteSentence extends SqlSentence<Void> implements Sentence {

	public static DeleteSentence ofGameObject(GameObject gameObject) {
		return new DeleteSentence()
				.addConditionalValue("identifier", gameObject.id())
				.addConditionalValue("name", gameObject.name())
				.addConditionalValue("type", gameObject.type())
				.addConditionalValue("texture", gameObject.texture())
				.addConditionalValue("width", gameObject.width())
				.addConditionalValue("height", gameObject.height())
				.addConditionalValue("collidable", gameObject.collidable());
	}

	public DeleteSentence addConditionalValue(String paramName, Object value) {
		addParam(paramName, value);
		return this;
	}

	@Override
	public String content() {
		StringBuilder conditionBuilder = new StringBuilder();

		List<?> paramFlattened = params.entrySet().stream()
				.flatMap(e -> Stream.of(e.getKey(), e.getValue()))
				.toList();

		for(int i = 0; i < paramFlattened.size(); i++) {
			if(i % 2 != 0) {
				conditionBuilder.append("=");
				conditionBuilder.append("?");
				continue;

			} else if(i >= 2) {
				conditionBuilder.append(" and ");
			}

			conditionBuilder.append(paramFlattened.get(i));
		}

		return "DELETE FROM game_objects WHERE (%s)".formatted(conditionBuilder.toString());
	}

	@Override
	public List<?> params() {
		return Arrays.asList(params.values().toArray());
	}
}
