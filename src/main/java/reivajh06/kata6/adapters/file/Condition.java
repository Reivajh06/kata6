package reivajh06.kata6.adapters.file;

import reivajh06.kata6.domain.model.GameObject;

import java.util.function.Function;
import java.util.function.Predicate;

public record Condition(Predicate<GameObject> predicate) {

	public static <T> Condition ofValue(Function<GameObject, T> gameObjectMapper, T value) {
		return new Condition(g -> gameObjectMapper.apply(g).equals(value));

	}

	public static <T> Condition valueDifferentFrom(Function<GameObject, T> gameObjectTFunction, T value) {
		return new Condition(g -> !gameObjectTFunction.apply(g).equals(value));

	}

	public static <T extends Comparable<? super T>> Condition valueLessThan(Function<GameObject, T> gameObjectMapper, T value, boolean inclusive) {
		return new Condition(
				g -> inclusive ?
						gameObjectMapper.apply(g).compareTo(value) <= 0
						: gameObjectMapper.apply(g).compareTo(value) < 0
		);


	}

	public static <T extends Comparable<? super T>> Condition valueGreaterThan(Function<GameObject, T> gameObjectMapper, T value, boolean inclusive) {
		return new Condition(
				g -> inclusive ?
						gameObjectMapper.apply(g).compareTo(value) >= 0
						: gameObjectMapper.apply(g).compareTo(value) > 0
		);
	}

	public boolean isValid(GameObject gameObject) {
		return predicate.test(gameObject);
	}
}
