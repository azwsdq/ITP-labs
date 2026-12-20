package edu.course.lab08;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class TaskFileApp {
    public static void main(String[] args) throws InterruptedException {
        if (args.length == 0) {
            System.out.println("Передайте пути к файлам задач через пробел.");
            return;
        }
        List<Path> files = new ArrayList<>();
        for (String arg : args) {
            files.add(Path.of(arg));
        }

        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(files, TaskFileCounter::countValidRecords, executor);
            for (TaskResult<Integer> result : results) {
                Path file = files.get(result.index());
                if (result.isSuccess()) {
                    System.out.println(file + ": " + result.value());
                } else {
                    System.out.println(file + ": ошибка (" + result.error().getMessage() + ")");
                }
            }
        } finally {
            executor.shutdown();
        }
    }
}
