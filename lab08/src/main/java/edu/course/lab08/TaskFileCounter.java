package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class TaskFileCounter {
    private static final String HEADER = "id;title;category;estimatedHours;status";
    private static final List<String> STATUSES = List.of("TODO", "IN_PROGRESS", "COMPLETED", "READY");

    public static int countValidRecords(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("Отсутствует или неверен заголовок: " + file);
        }

        int count = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (isValidRecord(lines.get(i))) {
                count++;
            }
        }
        return count;
    }

    private static boolean isValidRecord(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            return false;
        }
        for (String field : fields) {
            if (field.isBlank()) {
                return false;
            }
        }

        try {
            int hours = Integer.parseInt(fields[3].trim());
            return hours > 0 && STATUSES.contains(fields[4].trim());
        } catch (NumberFormatException invalidHours) {
            return false;
        }
    }
}
