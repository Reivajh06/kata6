package reivajh06.kata6.adapters.sql.sqlite.updates;

import reivajh06.kata6.adapters.sql.SqlSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.ports.RelationalUpdate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class DeleteSentence extends SqlSentence<Void> implements RelationalUpdate {

	public static DeleteSentence ofGameObject(GameObject gameObject) {
		return (DeleteSentence) new DeleteSentence()
				.addParam("identifier", gameObject.id())
				.addParam("name", gameObject.name())
				.addParam("type", gameObject.type())
				.addParam("texture", gameObject.texture())
				.addParam("width", gameObject.width())
				.addParam("height", gameObject.height())
				.addParam("collidable", gameObject.collidable());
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
