package reivajh06.kata6.adapters.sqlite.queries;

import reivajh06.kata6.adapters.sqlite.ResultMapper;
import reivajh06.kata6.adapters.sqlite.SqlSentence;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;
import reivajh06.kata6.ports.QuerySentence;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SelectSentence extends SqlSentence<GameObject> implements QuerySentence<GameObject> {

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

		return "SELECT * FROM game_objects %s".formatted(
				!params.isEmpty() ?
						"WHERE " + conditionBuilder
						: ""
		);
	}

	@Override
	public List<?> params() {
		return Arrays.asList(params.values().toArray());
	}
}
