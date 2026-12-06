package reivajh06.kata6.adapters.non_relational.file.updates;

import reivajh06.kata6.domain.Condition;
import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.adapters.non_relational.NonRelationalUpdate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileDelete implements NonRelationalUpdate {

	private final Set<Condition> conditions;

	public FileDelete() {
		this.conditions = new HashSet<>();
	}

	public FileDelete addCondition(Condition condition) {
		conditions.add(condition);
		return this;
	}

	@Override
	public List<GameObject> operate(List<GameObject> currentContent) {
		return currentContent.stream()
				.filter(this::notMatches)
				.toList();
	}

	private boolean notMatches(GameObject gameObject) {
		if(conditions.isEmpty()) return true;

		return !conditions.stream().allMatch(c -> c.isValid(gameObject));
	}

	@Override
	public List<?> params() {
		return List.of();
	}
}
