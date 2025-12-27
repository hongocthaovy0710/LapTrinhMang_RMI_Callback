package util;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileStorage {

    // ✅ đổi chỗ này nếu muốn
    private static final String BASE_DIR = "elearning-storage";

    public static String saveAssignmentFile(int classId, int assignmentId, String originalName, byte[] data) throws IOException {
        return save("assignments", classId, assignmentId, 0, originalName, data);
    }

    public static String saveSubmissionFile(int classId, int assignmentId, int studentId, String originalName, byte[] data) throws IOException {
        return save("submissions", classId, assignmentId, studentId, originalName, data);
    }

    private static String save(String type, int classId, int assignmentId, int studentId, String originalName, byte[] data) throws IOException {
        String safeName = sanitize(originalName);
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        Path dir;
        if (studentId == 0) {
            dir = Paths.get(BASE_DIR, type, String.valueOf(classId), String.valueOf(assignmentId));
        } else {
            dir = Paths.get(BASE_DIR, type, String.valueOf(classId), String.valueOf(assignmentId), String.valueOf(studentId));
        }

        Files.createDirectories(dir);

        String fileName = ts + "_" + safeName;
        Path filePath = dir.resolve(fileName);

        Files.write(filePath, data, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return filePath.toString();
    }

    public static byte[] readFile(String path) throws IOException {
        return Files.readAllBytes(Paths.get(path));
    }

    private static String sanitize(String name) {
        if (name == null) return "file.bin";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
