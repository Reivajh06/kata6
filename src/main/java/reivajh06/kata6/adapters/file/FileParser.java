package reivajh06.kata6.adapters.file;

import reivajh06.kata6.domain.model.GameObject;
import reivajh06.kata6.domain.model.GameObjectType;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileParser {

    private final String delimiter;

    public FileParser(String delimiter) {
        this.delimiter = delimiter;
    }

    public GameObject deserialize(String line) {
        String[] columns = line.split(delimiter);

        try {
            return new GameObject(
                    columns[0],
                    columns[1],
                    GameObjectType.valueOf(columns[2]),
                    columns[3],
                    Double.parseDouble(columns[4]),
                    Double.parseDouble(columns[5]),
                    Boolean.parseBoolean(columns[6])
            );

        } catch(NumberFormatException e) {
            throw new FileParserException("Error while parsing line %s, because either width or height is not correctly formatted".formatted(line), e);

        } catch(IllegalArgumentException e) {
            throw new FileParserException("Error while parsing line %s, game object type %s is not recognized".formatted(line, columns[2]), e);

        } catch(NullPointerException e) {
            throw new FileParserException("Error while parsing line %s, as some fields are missing", e);
        }
    }

    public String serialize(GameObject gameObject) {
        List<String> result = Stream.of(
                gameObject.id(),
                gameObject.name(),
                gameObject.type(),
                gameObject.texture(),
                gameObject.width(),
                gameObject.height(),
                gameObject.collidable()
        )
                .map(Object::toString)
                .toList();

        return String.join(
                delimiter,
                result
        );
    }

    public List<GameObject> parseAll(List<String> lines) {
        return lines.stream()
                .map(this::deserialize)
                .toList();
    }
}
