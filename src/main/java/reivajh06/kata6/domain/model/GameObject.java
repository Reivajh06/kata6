package reivajh06.kata6.domain.model;

public record GameObject(
		String id,
		String name,
		GameObjectType type,
		String texture,
		double width,
		double height,
		boolean collidable
) {
}
