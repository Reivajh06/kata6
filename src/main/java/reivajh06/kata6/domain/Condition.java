package reivajh06.kata6.domain;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectField;

public record Condition(GameObjectField field, Operator operator, Object value) {

	public enum Operator {
		EQUALS,
		DIFFERENT,
		LESS_THAN,
		LESS_OR_EQUAL,
		GREATER_THAN,
		GREATER_OR_EQUAL
	}

	public Condition {
		if(field == null || operator == null || value == null) {
			throw new IllegalArgumentException("A condition requires a field, an operator and a value");
		}

		if(!field.type().isInstance(value)) {
			throw new IllegalArgumentException("Field %s expects a %s value but received %s"
					.formatted(field, field.type().getSimpleName(), value.getClass().getSimpleName()));
		}
	}

	public static Condition ofValue(GameObjectField field, Object value) {
		return new Condition(field, Operator.EQUALS, value);
	}

	public static Condition valueDifferentFrom(GameObjectField field, Object value) {
		return new Condition(field, Operator.DIFFERENT, value);
	}

	public static Condition valueLessThan(GameObjectField field, Object value, boolean inclusive) {
		return new Condition(field, inclusive ? Operator.LESS_OR_EQUAL : Operator.LESS_THAN, value);
	}

	public static Condition valueGreaterThan(GameObjectField field, Object value, boolean inclusive) {
		return new Condition(field, inclusive ? Operator.GREATER_OR_EQUAL : Operator.GREATER_THAN, value);
	}

	public boolean isValid(GameObject gameObject) {
		int comparison = compare(field.valueOf(gameObject), value);

		return switch(operator) {
			case EQUALS -> comparison == 0;
			case DIFFERENT -> comparison != 0;
			case LESS_THAN -> comparison < 0;
			case LESS_OR_EQUAL -> comparison <= 0;
			case GREATER_THAN -> comparison > 0;
			case GREATER_OR_EQUAL -> comparison >= 0;
		};
	}

	@SuppressWarnings("unchecked")
	private static int compare(Object actual, Object expected) {
		return ((Comparable<Object>) actual).compareTo(expected);
	}
}
