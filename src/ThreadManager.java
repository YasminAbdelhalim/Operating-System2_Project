
package com.mycompany.wordstatisticsgui;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Runs one processing task per file using a fixed-size thread pool.
 * The actual file analysis is supplied by Person 3 as a Function<File, T>.
 */
public final class ThreadManager {

    private final int threadCount;

    /**
     * Uses the number of processors available to the JVM.
     */
    public ThreadManager() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Allows a custom thread count, useful for testing.
     */
    public ThreadManager(int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException(
                    "threadCount must be at least 1");
        }

        this.threadCount = threadCount;
    }

    public int getThreadCount() {
        return threadCount;
    }

    /**
     * Processes all files concurrently.
     * Results are returned in the same order as the input files.
     * The callback is called as each file finishes.
     *
     * @param files files received from Person 1
     * @param processor file-processing function supplied by Person 3
     * @param onResult optional callback for Person 4 to aggregate results
     */
    public <T> List<T> processFiles(
            List<File> files,
            Function<File, T> processor,
            BiConsumer<File, T> onResult)
            throws InterruptedException, ExecutionException {

        Objects.requireNonNull(files, "files must not be null");
        Objects.requireNonNull(processor, "processor must not be null");

        // Validate all files before starting threads
        for (File file : files) {
            Objects.requireNonNull(
                    file, "file must not be null");
        }

        ExecutorService pool =
                Executors.newFixedThreadPool(threadCount);

        CompletionService<FileResult<T>> completion =
                new ExecutorCompletionService<>(pool);

        List<Future<FileResult<T>>> futures =
                new ArrayList<>();

        List<T> orderedResults = new ArrayList<>(
                Collections.nCopies(files.size(), null));

        try {

            // Submit one task for each file
            for (int i = 0; i < files.size(); i++) {

                final int index = i;
                final File file = files.get(i);

                Callable<FileResult<T>> task = () -> {

                    // Process the file using Person 3's method
                    T result = processor.apply(file);

                    // Send result to Person 4 if callback exists
                    if (onResult != null) {
                        onResult.accept(file, result);
                    }

                    return new FileResult<>(index, result);
                };

                futures.add(completion.submit(task));
            }

            // Collect completed tasks
            // Results keep the original input order
            for (int i = 0; i < files.size(); i++) {

                FileResult<T> completed =
                        completion.take().get();

                orderedResults.set(
                        completed.index(),
                        completed.result());
            }

            return orderedResults;

        } catch (InterruptedException e) {

            for (Future<?> future : futures) {
                future.cancel(true);
            }

            Thread.currentThread().interrupt();
            throw e;

        } catch (ExecutionException | RuntimeException e) {

            for (Future<?> future : futures) {
                future.cancel(true);
            }

            throw e;

        } finally {
            pool.shutdown();
        }
    }

    /**
     * Stores the original index and processing result.
     */
    private record FileResult<T>(
            int index,
            T result) {
    }
}
