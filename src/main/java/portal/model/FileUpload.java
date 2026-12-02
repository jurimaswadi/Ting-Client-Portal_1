package portal.model;

import java.time.LocalDateTime;

import portal.service.FileError;
import portal.service.FileException;
import portal.service.FileValidator;

/**
 * Class diagram: FileUpload (filename, fileType, fileSizeBytes; validateSize, validateType, remove, reselect).
 * One selected file, shown to the user as name, type and size (FR-06). Until it is submitted the
 * user may remove it or pick another one. A FileUpload belongs to 0..1 ClientAction or ClientRequest.
 */
public class FileUpload {

    private String filename;
    private String fileType;
    private long fileSizeBytes;
    private byte[] content;

    // filled in when the file is submitted
    private boolean submitted;
    private String fileId;
    private String projectId;
    private User uploadedBy;
    private LocalDateTime uploadedAt;

    public FileUpload(String filename, byte[] content) {
        load(filename, content);
    }

    private void load(String rawName, byte[] data) {
        if (data == null) {
            throw new FileException(FileError.NO_FILE);
        }
        this.filename = FileValidator.cleanName(rawName); // throws NO_FILE / BAD_NAME
        this.content = data.clone();
        this.fileSizeBytes = data.length;
        this.fileType = FileValidator.typeOf(this.filename);
    }

    /** 1 byte to 10 MB. */
    public boolean validateSize() {
        return content != null && FileValidator.isSizeAllowed(fileSizeBytes);
    }

    /** PDF, PNG, JPEG, DOCX or XLSX. */
    public boolean validateType() {
        return filename != null && FileValidator.isTypeAllowed(filename);
    }

    /** Throws the specific FileException for the first rule that fails. */
    public void validate() {
        if (filename == null) {
            throw new FileException(FileError.NO_FILE);
        }
        if (!validateType()) {
            throw new FileException(FileError.TYPE_NOT_ALLOWED);
        }
        if (fileSizeBytes < FileValidator.MIN_SIZE_BYTES) {
            throw new FileException(FileError.EMPTY_FILE);
        }
        if (!validateSize()) {
            throw new FileException(FileError.TOO_LARGE);
        }
        if (!FileValidator.contentMatchesType(filename, content)) {
            throw new FileException(FileError.CONTENT_MISMATCH);
        }
    }

    /** Clears the selection (only before submission). */
    public void remove() {
        requireNotSubmitted();
        filename = null;
        fileType = null;
        fileSizeBytes = 0;
        content = null;
    }

    /** Replaces the selection with another file (only before submission). */
    public void reselect(String newFilename, byte[] newContent) {
        requireNotSubmitted();
        load(newFilename, newContent);
    }

    private void requireNotSubmitted() {
        if (submitted) {
            throw new FileException(FileError.INVALID_STATE);
        }
    }

    /** Called by FileUploadService after the file passed every check. */
    public void markSubmitted(String fileId, String projectId, User uploadedBy, LocalDateTime when) {
        requireNotSubmitted();
        this.submitted = true;
        this.fileId = fileId;
        this.projectId = projectId;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = when;
    }

    public boolean isSelected() { return filename != null; }
    public boolean isSubmitted() { return submitted; }
    public String getFilename() { return filename; }
    public String getFileType() { return fileType; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public byte[] getContent() { return content == null ? null : content.clone(); }
    public String getFileId() { return fileId; }
    public String getProjectId() { return projectId; }
    public User getUploadedBy() { return uploadedBy; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

    @Override
    public String toString() {
        return isSelected()
                ? filename + " (" + fileType + ", " + fileSizeBytes + " bytes" + (submitted ? ", submitted)" : ")")
                : "(no file selected)";
    }
}
