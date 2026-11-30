package portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portal.model.FileUpload;
import portal.model.Role;
import portal.model.User;

/** CF-03 / FR-06: file selection, validation, remove / reselect, submit. */
class FileUploadServiceTest {

    private static final byte[] PDF = "%PDF-1.4 hello".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 1};
    private static final byte[] ZIP = {'P', 'K', 3, 4, 0};

    private User contributor;
    private User viewer;
    private User outsider;
    private FileUploadService service;

    @BeforeEach
    void setUp() {
        contributor = new User("u1", "Noor", Role.CONTRIBUTOR, "Acme", Set.of("P1"));
        viewer = new User("u2", "Lina", Role.VIEWER, "Acme", Set.of("P1"));
        outsider = new User("u3", "Omar", Role.CONTRIBUTOR, "Other", Set.of("P9"));
        service = new FileUploadService();
    }

    private FileError errorOf(Runnable r) {
        return assertThrows(FileException.class, r::run).getError();
    }

    private byte[] withHeader(byte[] header, int size) {
        byte[] data = new byte[size];
        System.arraycopy(header, 0, data, 0, header.length);
        return data;
    }

    @Test
    void selectShowsNameTypeAndSize() {
        FileUpload u = service.select(contributor, "brief.pdf", PDF);
        assertEquals("brief.pdf", u.getFilename());
        assertEquals("PDF", u.getFileType());
        assertEquals(Long.valueOf(PDF.length), Long.valueOf(u.getFileSizeBytes()));
    }

    @Test
    void allFiveTypesAreAccepted() {
        assertEquals("PNG", service.select(contributor, "a.png", PNG).getFileType());
        assertEquals("JPEG", service.select(contributor, "a.jpg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1}).getFileType());
        assertEquals("JPEG", service.select(contributor, "a.JPEG", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1}).getFileType());
        assertEquals("DOCX", service.select(contributor, "a.docx", ZIP).getFileType());
        assertEquals("XLSX", service.select(contributor, "a.xlsx", ZIP).getFileType());
    }

    @Test
    void viewerCannotSelectOrSubmit() {
        assertEquals(FileError.NOT_PERMITTED, errorOf(() -> service.select(viewer, "a.pdf", PDF)));
        FileUpload u = service.select(contributor, "a.pdf", PDF);
        assertEquals(FileError.NOT_PERMITTED, errorOf(() -> service.submit(viewer, "P1", u)));
    }

    @Test
    void cannotSubmitToProjectWithoutAccess() {
        FileUpload u = service.select(outsider, "a.pdf", PDF);
        assertEquals(FileError.NOT_FOUND, errorOf(() -> service.submit(outsider, "P1", u)));
        assertEquals(FileError.NOT_FOUND, errorOf(() -> service.submit(outsider, null, u)));
    }

    @Test
    void missingFileOrNameIsRejected() {
        assertEquals(FileError.NO_FILE, errorOf(() -> service.select(contributor, null, PDF)));
        assertEquals(FileError.NO_FILE, errorOf(() -> service.select(contributor, "  ", PDF)));
        assertEquals(FileError.NO_FILE, errorOf(() -> service.select(contributor, "a.pdf", null)));
    }

    @Test
    void zeroByteFileIsRejectedButOneByteSizeRuleHolds() {
        assertEquals(FileError.EMPTY_FILE, errorOf(() -> service.select(contributor, "a.pdf", new byte[0])));
        assertTrue(new FileUpload("a.pdf", PDF).validateSize());
        assertFalse(new FileUpload("a.pdf", new byte[0]).validateSize());
    }

    @Test
    void tenMegabytesIsOkAndOneByteMoreIsNot() {
        FileUpload ok = service.select(contributor, "a.pdf", withHeader(PDF, (int) FileValidator.MAX_SIZE_BYTES));
        assertTrue(ok.validateSize());
        assertEquals(FileError.TOO_LARGE,
                errorOf(() -> service.select(contributor, "a.pdf", withHeader(PDF, (int) FileValidator.MAX_SIZE_BYTES + 1))));
    }

    @Test
    void notAllowedTypesAreRejected() {
        assertEquals(FileError.TYPE_NOT_ALLOWED, errorOf(() -> service.select(contributor, "run.exe", PDF)));
        assertEquals(FileError.TYPE_NOT_ALLOWED, errorOf(() -> service.select(contributor, "notes.txt", PDF)));
        assertEquals(FileError.TYPE_NOT_ALLOWED, errorOf(() -> service.select(contributor, "noext", PDF)));
        assertEquals(FileError.TYPE_NOT_ALLOWED, errorOf(() -> service.select(contributor, "a.pdf.exe", PDF)));
        assertFalse(new FileUpload("a.exe", PDF).validateType());
    }

    @Test
    void contentMustMatchExtension() {
        byte[] fake = "not really a pdf".getBytes(StandardCharsets.US_ASCII);
        assertEquals(FileError.CONTENT_MISMATCH, errorOf(() -> service.select(contributor, "a.pdf", fake)));
        assertEquals(FileError.CONTENT_MISMATCH, errorOf(() -> service.select(contributor, "a.png", PDF)));
    }

    @Test
    void folderPartOfNameIsRemovedAndBadNamesRejected() {
        assertEquals("evil.pdf", service.select(contributor, "../../etc/evil.pdf", PDF).getFilename());
        assertEquals("c.pdf", service.select(contributor, "C:\\temp\\c.pdf", PDF).getFilename());
        assertEquals(FileError.BAD_NAME, errorOf(() -> service.select(contributor, "folder/", PDF)));
        assertEquals(FileError.BAD_NAME, errorOf(() -> service.select(contributor, ".hidden.pdf", PDF)));
        assertEquals(FileError.BAD_NAME, errorOf(() -> service.select(contributor, "a\0.pdf", PDF)));
        assertEquals(FileError.BAD_NAME, errorOf(() -> service.select(contributor, "a".repeat(200) + ".pdf", PDF)));
    }

    @Test
    void removeClearsTheSelectionAndCannotBeSubmitted() {
        FileUpload u = service.select(contributor, "a.pdf", PDF);
        u.remove();
        assertFalse(u.isSelected());
        assertEquals(FileError.NO_FILE, errorOf(() -> service.submit(contributor, "P1", u)));
    }

    @Test
    void reselectReplacesTheFile() {
        FileUpload u = service.select(contributor, "a.pdf", PDF);
        u.reselect("b.png", PNG);
        assertEquals("b.png", u.getFilename());
        assertEquals("PNG", u.getFileType());
        service.submit(contributor, "P1", u);
        assertEquals(1, service.getFilesForProject(viewer, "P1").size());
    }

    @Test
    void reselectedInvalidFileIsCaughtAtSubmit() {
        FileUpload u = service.select(contributor, "a.pdf", PDF);
        u.reselect("virus.exe", PDF);
        assertEquals(FileError.TYPE_NOT_ALLOWED, errorOf(() -> service.submit(contributor, "P1", u)));
        assertTrue(service.getFilesForProject(contributor, "P1").isEmpty());
    }

    @Test
    void submittedFileCannotBeRemovedReselectedOrSubmittedAgain() {
        FileUpload u = service.select(contributor, "a.pdf", PDF);
        service.submit(contributor, "P1", u);
        assertTrue(u.isSubmitted());
        assertEquals(FileError.INVALID_STATE, errorOf(u::remove));
        assertEquals(FileError.INVALID_STATE, errorOf(() -> u.reselect("b.png", PNG)));
        assertEquals(FileError.INVALID_STATE, errorOf(() -> service.submit(contributor, "P1", u)));
    }

    @Test
    void outsiderCannotSeeOrOpenSubmittedFiles() {
        FileUpload u = service.submit(contributor, "P1", service.select(contributor, "a.pdf", PDF));
        assertTrue(service.getFilesForProject(outsider, "P1").isEmpty());
        assertEquals(FileError.NOT_FOUND, errorOf(() -> service.getFile(outsider, u.getFileId())));
        assertEquals(FileError.NOT_FOUND, errorOf(() -> service.getFile(outsider, "NOPE")));
        assertEquals("a.pdf", service.getFile(viewer, u.getFileId()).getFilename());
    }

    @Test
    void storedContentCannotBeChangedFromOutside() {
        byte[] data = PDF.clone();
        FileUpload u = service.select(contributor, "a.pdf", data);
        data[0] = 'X';
        assertEquals(Byte.valueOf((byte) '%'), Byte.valueOf(u.getContent()[0]));
    }
}
