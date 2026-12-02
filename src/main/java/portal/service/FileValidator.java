package portal.service;

import java.util.Locale;
import java.util.Map;

/**
 * Validation rules for FR-06. Pure logic with no state, so it is easy to test.
 * Allowed: PDF, PNG, JPEG, DOCX, XLSX. Size: 1 byte to 10 MB.
 */
public final class FileValidator {

    public static final long MIN_SIZE_BYTES = 1;
    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;
    public static final int MAX_NAME_LENGTH = 150;

    private static final byte[] PDF = {'%', 'P', 'D', 'F'};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] ZIP = {'P', 'K', 0x03, 0x04}; // docx and xlsx are zip files

    /** extension -> display type name shown to the user. */
    private static final Map<String, String> TYPES = Map.of(
            "pdf", "PDF", "png", "PNG", "jpg", "JPEG", "jpeg", "JPEG", "docx", "DOCX", "xlsx", "XLSX");

    /** extension -> the first bytes a real file of that type starts with. */
    private static final Map<String, byte[]> SIGNATURES = Map.of(
            "pdf", PDF, "png", PNG, "jpg", JPG, "jpeg", JPG, "docx", ZIP, "xlsx", ZIP);

    private FileValidator() { }

    public static boolean isTypeAllowed(String fileName) {
        return TYPES.containsKey(extensionOf(fileName));
    }

    /** "PDF", "JPEG", ... or "UNKNOWN". */
    public static String typeOf(String fileName) {
        return TYPES.getOrDefault(extensionOf(fileName), "UNKNOWN");
    }

    public static boolean isSizeAllowed(long sizeBytes) {
        return sizeBytes >= MIN_SIZE_BYTES && sizeBytes <= MAX_SIZE_BYTES;
    }

    /** True when the first bytes match the extension (a renamed .exe cannot pass as .pdf). */
    public static boolean contentMatchesType(String fileName, byte[] content) {
        byte[] signature = SIGNATURES.get(extensionOf(fileName));
        if (signature == null || content == null || content.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (content[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    /** Removes any folder part (blocks ../ tricks) and rejects odd names. */
    public static String cleanName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new FileException(FileError.NO_FILE);
        }
        String name = raw.trim();
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        name = name.substring(slash + 1).trim();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH || name.startsWith(".")
                || name.chars().anyMatch(Character::isISOControl)) {
            throw new FileException(FileError.BAD_NAME);
        }
        return name;
    }

    /** Last extension only, lower case. "a.pdf.exe" gives "exe" (so it is rejected). */
    static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
