package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (T input : inputs) {
            int index = results.size();
            try {
                results.add(TaskResult.success(index, function.apply(input)));
            } catch (InterruptedException interrupted) {
                // Последовательный метод работает в потоке вызывающего и не объявляет throws.
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Обработка прервана", interrupted);
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Future<R>> futures = new ArrayList<>();
        try {
            for (T input : inputs) {
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }

            List<TaskResult<R>> results = new ArrayList<>();
            for (int i = 0; i < futures.size(); i++) {
                try {
                    results.add(TaskResult.success(i, futures.get(i).get()));
                } catch (ExecutionException failedTask) {
                    Throwable cause = failedTask.getCause();
                    if (cause instanceof Exception) {
                        results.add(TaskResult.failure(i, (Exception) cause));
                    } else {
                        // Ошибку JVM не превращаем в обычную ошибку элемента.
                        throw (Error) cause;
                    }
                }
            }
            return results;
        } catch (InterruptedException | RuntimeException | Error aborted) {
            // Отменяем только свои задачи. Сам executor принадлежит вызывающему коду.
            for (Future<R> future : futures) {
                future.cancel(true);
            }
            throw aborted;
        }
    }
}
