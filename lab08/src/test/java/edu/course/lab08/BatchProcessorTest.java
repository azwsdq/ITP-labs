package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {
    private final BatchProcessor<String, Integer> processor = new BatchProcessor<>();

    @Test
    void emptyBatchDoesNotCallFunction() throws InterruptedException {
        TaskFunction<String, Integer> unexpected = input -> {
            throw new AssertionError("Пустой вход не содержит задач");
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processSequentially(List.of(), unexpected).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), unexpected, pool).isEmpty());
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void bothModesKeepOriginalInputAndSuccessfulNeighborsOfFailure() throws InterruptedException {
        List<String> inputs = new ArrayList<>(List.of("abc", "bad", "x"));
        List<String> original = new ArrayList<>(inputs);
        IOException problem = new IOException("Некорректная запись");
        TaskFunction<String, Integer> length = text -> {
            if (text.equals("bad")) {
                throw problem;
            }
            return text.length();
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            checkMixedBatch(processor.processSequentially(inputs, length), problem);
            assertEquals(original, inputs);
            checkMixedBatch(processor.processConcurrently(inputs, length, pool), problem);
            assertEquals(original, inputs);
        } finally {
            pool.shutdown();
        }
    }

    private void checkMixedBatch(List<TaskResult<Integer>> results, Exception problem) {
        assertEquals(3, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
        }
        assertTrue(results.get(0).isSuccess());
        assertEquals(3, results.get(0).value());
        assertFalse(results.get(1).isSuccess());
        assertNull(results.get(1).value());
        assertSame(problem, results.get(1).error());
        assertTrue(results.get(2).isSuccess());
        assertEquals(1, results.get(2).value());
    }

    @Test
    void keepsInputOrderEvenWhenSecondTaskFinishesFirst() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Semaphore secondFinished = new Semaphore(0);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of("first", "second"), name -> {
                        if (name.equals("first")) {
                            if (!secondFinished.tryAcquire(10, TimeUnit.SECONDS)) {
                                throw new IllegalStateException("Вторая задача не завершилась");
                            }
                            return 10;
                        }
                        // Первый поток ждёт; второй возьмёт сигнал из очереди только после возврата 20.
                        pool.execute(secondFinished::release);
                        return 20;
                    }, pool);
            assertEquals(0, results.get(0).index());
            assertEquals(10, results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals(20, results.get(1).value());
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void ownerCanReuseExecutorAndThenShutItDown() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of("a", "bb"), String::length, pool);
            assertFalse(pool.isShutdown());
            assertEquals(42, pool.submit(() -> 42).get());
        } finally {
            pool.shutdown();
        }
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
    }

    @Test
    void interruptedWaitCancelsUnfinishedWorkButNotExecutor() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Thread caller = Thread.currentThread();
        Semaphore blockWorker = new Semaphore(0);
        Semaphore workerCancelled = new Semaphore(0);
        try {
            assertThrows(InterruptedException.class, () -> processor.processConcurrently(
                    List.of("file"), file -> {
                        caller.interrupt();
                        try {
                            if (!blockWorker.tryAcquire(10, TimeUnit.SECONDS)) {
                                throw new IllegalStateException("Отмена задачи не поступила");
                            }
                        } catch (InterruptedException cancelled) {
                            workerCancelled.release();
                            throw cancelled;
                        }
                        return 1;
                    }, pool));
            assertTrue(workerCancelled.tryAcquire(10, TimeUnit.SECONDS));
            assertFalse(pool.isShutdown());
        } finally {
            blockWorker.release();
            pool.shutdown();
        }
    }

    @Test
    void interruptionInsideWorkerIsAnErrorOfThatItem() throws InterruptedException {
        InterruptedException interrupted = new InterruptedException("Задача прервана");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of("bad", "ok"), text -> {
                        if (text.equals("bad")) {
                            throw interrupted;
                        }
                        return text.length();
                    }, pool);
            assertFalse(results.get(0).isSuccess());
            assertSame(interrupted, results.get(0).error());
            assertEquals(2, results.get(1).value());
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void sequentialInterruptionRestoresInterruptFlagAndStopsTheBatch() {
        InterruptedException interrupted = new InterruptedException("Стоп");
        try {
            IllegalStateException stopped = assertThrows(IllegalStateException.class,
                    () -> processor.processSequentially(List.of("first", "second"), name -> {
                        if (name.equals("second")) {
                            throw new AssertionError("Обработка должна была остановиться");
                        }
                        throw interrupted;
                    }));
            assertSame(interrupted, stopped.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted(); // Не передаём флаг потоку следующего теста.
        }
    }
}
