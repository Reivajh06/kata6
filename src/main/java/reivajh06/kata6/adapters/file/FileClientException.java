package reivajh06.kata6.adapters.file;

public class FileClientException extends RuntimeException {

    public FileClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileClientException(String message) {
        super(message);
    }
}
