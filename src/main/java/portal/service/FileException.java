package portal.service;

/** Thrown when an upload or file lookup fails. The UI shows getError() mapped to a localized message. */
public class FileException extends RuntimeException {

    private final FileError error;

    public FileException(FileError error) {
        super(error.getDefaultMessage());
        this.error = error;
    }

    public FileError getError() {
        return error;
    }
}
