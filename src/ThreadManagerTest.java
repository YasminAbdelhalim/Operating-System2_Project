
package com.mycompany.wordstatisticsgui;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Small standalone test for Person 2's ThreadManager.
 */
public final class ThreadManagerTest {

    public static void main(String[] args) throws Exception {

        // Create temporary directory
        Path tempDir = Files.createTempDirectory("thread-manager-test");

        Path a = Files.writeString(
                tempDir.resolve("a.txt"), "hello world");

        Path b = Files.writeString(
                tempDir.resolve("b.txt"), "is are you");

        Path c = Files.writeString(
                tempDir.resolve("c.txt"), "one two three four");

        // Convert Path objects to File objects
        List<File> files = List.of(
                a.toFile(),
                b.toFile(),
                c.toFile()
        );

        // Create ThreadManager with 2 threads
        ThreadManager manager = new ThreadManager(2);

        AtomicInteger callbacks = new AtomicInteger();

        // Temporary processor for testing only
        List<Integer> wordCounts = manager.processFiles(
                files,

                file -> {
                    try {
                        Thread.sleep(100);

                        String content = Files.readString(file.toPath()).trim();

                        return content.isEmpty()
                                ? 0
                                : content.split("\\s+").length;

                    } catch (Exception e) {
                        throw new RuntimeException(
                                "Could not process " + file, e);
                    }
                },

                (file, result) -> {
                    System.out.println(
                            "Finished: " + file.getName()
                            + " -> " + result + " words");

                    callbacks.incrementAndGet();
                }
        );

        // Check results
        if (!wordCounts.equals(List.of(2, 3, 4))) {
            throw new AssertionError(
                    "Unexpected results: " + wordCounts);
        }

        // Check callback count
        if (callbacks.get() != 3) {
            throw new AssertionError(
                    "Expected 3 callbacks, got " + callbacks.get());
        }

        // Display test information
        System.out.println(
                "Processors available: "
                + Runtime.getRuntime().availableProcessors());

        System.out.println(
                "Thread pool size used: "
                + manager.getThreadCount());

        System.out.println(
                "Results in input order: " + wordCounts);

        System.out.println("TEST PASSED");

        // Delete temporary files
        Files.deleteIfExists(a);
        Files.deleteIfExists(b);
        Files.deleteIfExists(c);
        Files.deleteIfExists(tempDir);
    }
}
