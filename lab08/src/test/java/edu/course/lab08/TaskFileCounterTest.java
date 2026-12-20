package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileCounterTest {
    private static final String HEADER = "id;title;category;estimatedHours;status";
    @TempDir
    Path tempDir;

    @Test
    void countsOnlyValidTaskRecords() throws IOException {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, List.of(HEADER,
                "T-1;Подготовить релиз;backend;8;READY",
                "T-2;Проверить сборку;test;1;IN_PROGRESS",
                "",
                "T-3; ;test;1;TODO",
                "T-4;Task;test;0;TODO",
                "T-5;Task;test;-2;TODO",
                "T-6;Task;test;two;TODO",
                "T-7;Task;test;3;UNKNOWN",
                "T-8;Task;test;3;",
                "T-9;Task;3;TODO",
                "T-10;Task;test;3;TODO;extra"), StandardCharsets.UTF_8);
        assertEquals(2, TaskFileCounter.countValidRecords(file));
    }

    @Test
    void aHeaderWithoutDataIsAValidEmptyFile() throws IOException {
        Path empty = tempDir.resolve("no-data.txt");
        Files.write(empty, List.of(HEADER), StandardCharsets.UTF_8);
        assertEquals(0, TaskFileCounter.countValidRecords(empty));
    }

    @Test
    void rejectsBothMissingAndInvalidHeaders() throws IOException {
        Path empty = tempDir.resolve("empty.txt");
        Files.createFile(empty);
        assertThrows(IOException.class, () -> TaskFileCounter.countValidRecords(empty));

        Path wrong = tempDir.resolve("wrong.txt");
        Files.write(wrong, List.of("id;title", "T-1;Title"), StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> TaskFileCounter.countValidRecords(wrong));
    }

    @Test
    void returnsCountOrSourceErrorForEachIndependentFile() throws Exception {
        Path first = tempDir.resolve("первая.txt");
        Path missing = tempDir.resolve("absent.txt");
        Path last = tempDir.resolve("третья.txt");
        Files.write(first, List.of(HEADER, "T-1;Task;DEV;3;COMPLETED"), StandardCharsets.UTF_8);
        Files.write(last, List.of(HEADER, "T-2;Task;DEV;2;TODO", "T-3;Task;DEV;2;READY"),
                StandardCharsets.UTF_8);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
            List<TaskResult<Integer>> result = processor.processConcurrently(
                    List.of(first, missing, last), TaskFileCounter::countValidRecords, pool);
            assertEquals(1, result.get(0).value());
            assertFalse(result.get(1).isSuccess());
            assertEquals(1, result.get(1).index());
            assertTrue(result.get(1).error() instanceof NoSuchFileException);
            assertEquals(2, result.get(2).value());
        } finally {
            pool.shutdown();
        }
    }
}
