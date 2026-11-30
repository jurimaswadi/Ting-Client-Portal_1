package portal.service;

/** Every way a file upload can fail (NFR-08: one distinct, non-leaking message each). */
public enum FileError {
    NOT_FOUND("error.file.notFound", "This file is unavailable or was not found."),
    NOT_PERMITTED("error.file.notPermitted", "You do not have permission to upload files."),
    NO_FILE("error.file.noFile", "Please choose a file to upload."),
    EMPTY_FILE("error.file.empty", "The file is empty."),
    TOO_LARGE("error.file.tooLarge", "The file is larger than the allowed size (10 MB)."),
    BAD_NAME("error.file.badName", "The file name is not valid."),
    TYPE_NOT_ALLOWED("error.file.typeNotAllowed", "This file type is not allowed."),
    CONTENT_MISMATCH("error.file.contentMismatch", "The file content does not match its type."),
    INVALID_STATE("error.file.invalidState", "This file can no longer be changed.");

    private final String messageKey;
    private final String defaultMessage;

    FileError(String messageKey, String defaultMessage) {
        this.messageKey = messageKey;
        this.defaultMessage = defaultMessage;
    }

    public String getMessageKey() { return messageKey; }
    public String getDefaultMessage() { return defaultMessage; }
}
