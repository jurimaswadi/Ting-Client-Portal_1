package portal.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import portal.model.FileUpload;
import portal.model.User;

/**
 * Task 4 (CF-03 / FR-06): select, validate and submit one file.
 * Follows the request pipeline: authorization -> validation -> business logic.
 * Holds files in memory for now; later it can use the team's DataRepository.
 */
public class FileUploadService {

    private final Map<String, FileUpload> submitted = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Step 1: the user picks a file. Checks: permission, then all validation rules.
     * Returns a FileUpload the UI can show (name, type, size) and still remove/reselect.
     */
    public FileUpload select(User user, String fileName, byte[] content) {
        requireUploader(user);
        FileUpload upload = new FileUpload(fileName, content);
        upload.validate();
        return upload;
    }

    /** Step 2: the user submits. Checks: permission, project access, state, validation again. */
    public FileUpload submit(User user, String projectId, FileUpload upload) {
        requireUploader(user);
        if (projectId == null || !user.canAccessProject(projectId)) {
            throw new FileException(FileError.NOT_FOUND); // same message as a missing project
        }
        if (upload == null || !upload.isSelected()) {
            throw new FileException(FileError.NO_FILE);
        }
        if (upload.isSubmitted()) {
            throw new FileException(FileError.INVALID_STATE);
        }
        upload.validate(); // re-check: reselect() may have changed the file
        upload.markSubmitted("F" + nextId++, projectId, user, LocalDateTime.now());
        submitted.put(upload.getFileId(), upload);
        return upload;
    }

    /** Submitted files of one project the user can access (empty list otherwise). */
    public List<FileUpload> getFilesForProject(User user, String projectId) {
        List<FileUpload> result = new ArrayList<>();
        if (user == null || projectId == null || !user.canAccessProject(projectId)) {
            return result;
        }
        for (FileUpload f : submitted.values()) {
            if (f.getProjectId().equals(projectId)) {
                result.add(f);
            }
        }
        return result;
    }

    public FileUpload getFile(User user, String fileId) {
        FileUpload f = submitted.get(fileId);
        if (f == null || user == null || !user.canAccessProject(f.getProjectId())) {
            throw new FileException(FileError.NOT_FOUND);
        }
        return f;
    }

    private void requireUploader(User user) {
        if (user == null || !user.hasPermission(User.UPLOAD_FILE)) {
            throw new FileException(FileError.NOT_PERMITTED);
        }
    }
}
