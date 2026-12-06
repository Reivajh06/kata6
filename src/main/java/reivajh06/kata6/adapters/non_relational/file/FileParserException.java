package reivajh06.kata6.adapters.non_relational.file;

public class FileParserException extends RuntimeException {

    public FileParserException(String message) {
        super(message);
    }

    public FileParserException(String message, Throwable cause) {
        super(message, cause);
    }
}
