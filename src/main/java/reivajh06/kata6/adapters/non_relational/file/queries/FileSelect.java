package reivajh06.kata6.adapters.non_relational.file.queries;

import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.adapters.relational.sql.ResultMapper;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.adapters.non_relational.NonRelationalQuery;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileSelect implements NonRelationalQuery {

	private final Set<Condition> conditions;

	public FileSelect() {
		this.conditions = new HashSet<>();
	}

	public FileSelect addCondition(Condition condition) {
		conditions.add(condition);
		return this;
	}

	@Override
	public List<GameObject> operate(List<GameObject> currentContent) {
		return currentContent.stream()
				.filter(this::isValid)
				.toList();
	}

	private boolean isValid(GameObject gameObject) {
		return conditions.stream().allMatch(c -> c.isValid(gameObject));
	}

	@Override
	public List<?> params() {
		return List.of();
	}

	@Override
	public <R> ResultMapper<R> mapper() {
		return null;
	}
}
