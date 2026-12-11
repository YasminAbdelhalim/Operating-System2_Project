import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Standalone tests for StatisticsManager (run with: java StatisticsManagerTest).
 * Covers: aggregation, tie-break, case normalization, empty file, failed file,
 * reset, snapshot immutability, and a concurrency stress test.
 */
public class StatisticsManagerTest {

    private static int passed = 0;
    private static int failed = 0;

    private static FileStatistics fs(long w, long i, long a, long y,
                                     String longest, String shortest) {
        return new FileStatistics(new File("f.txt"), w, i, a, y, longest, shortest);
    }

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("PASS  " + name); }
        else    { failed++; System.out.println("FAIL  " + name); }
    }

    public static void main(String[] args) throws Exception {

        // 1. initial snapshot
        StatisticsManager m = new StatisticsManager();
        DirectoryStatistics s = m.getSnapshot();
        check("initial: all zero and empty words",
                s.getTotalWords() == 0 && s.getProcessedFiles() == 0
                && s.getFailedFiles() == 0 && s.getLongestWord().isEmpty()
                && s.getShortestWord().isEmpty());

        // 2. aggregation of two files
        m.addFileStatistics(fs(5, 1, 0, 2, "algorithm", "path"));
        s = m.addFileStatistics(fs(15, 4, 2, 2, "network", "data"));
        check("totals summed", s.getTotalWords() == 20 && s.getIsCount() == 5
                && s.getAreCount() == 2 && s.getYouCount() == 4);
        check("processedFiles == 2", s.getProcessedFiles() == 2);
        check("longest = algorithm", s.getLongestWord().equals("algorithm"));
        check("shortest = data (4) beats path (4) alphabetically",
                s.getShortestWord().equals("data"));

        // 3. tie-break on longest (same length, alphabetically first)
        m.reset();
        m.addFileStatistics(fs(1, 0, 0, 0, "zebra", "zebra"));
        s = m.addFileStatistics(fs(1, 0, 0, 0, "apple", "apple"));
        check("tie-break longest -> apple", s.getLongestWord().equals("apple"));
        check("tie-break shortest -> apple", s.getShortestWord().equals("apple"));

        // 4. case normalization
        m.reset();
        s = m.addFileStatistics(fs(1, 0, 0, 0, "HELLO", "HELLO"));
        check("words stored lowercase", s.getLongestWord().equals("hello"));

        // 5. empty file counts as processed, does not change words
        m.reset();
        m.addFileStatistics(fs(3, 0, 0, 0, "cat", "an"));
        s = m.addFileStatistics(fs(0, 0, 0, 0, "", ""));
        check("empty file: processedFiles 2", s.getProcessedFiles() == 2);
        check("empty file: words unchanged",
                s.getLongestWord().equals("cat") && s.getShortestWord().equals("an"));

        // 6. only empty files -> empty strings
        m.reset();
        s = m.addFileStatistics(fs(0, 0, 0, 0, "", ""));
        check("only empty file: words are empty strings",
                s.getLongestWord().isEmpty() && s.getShortestWord().isEmpty()
                && s.getProcessedFiles() == 1);

        // 7. failed file
        m.reset();
        m.addFileStatistics(fs(2, 0, 0, 0, "ab", "ab"));
        s = m.recordFailedFile();
        check("failedFiles == 1 and totals untouched",
                s.getFailedFiles() == 1 && s.getProcessedFiles() == 1
                && s.getTotalWords() == 2);

        // 8. snapshot is a separate immutable object
        DirectoryStatistics before = m.getSnapshot();
        m.addFileStatistics(fs(10, 0, 0, 0, "abcdefghij", "a"));
        check("old snapshot did not change", before.getTotalWords() == 2);

        // 9. reset
        m.reset();
        s = m.getSnapshot();
        check("reset clears everything",
                s.getTotalWords() == 0 && s.getProcessedFiles() == 0
                && s.getFailedFiles() == 0 && s.getLongestWord().isEmpty());

        // 10. null input
        boolean threw = false;
        try { m.addFileStatistics(null); } catch (IllegalArgumentException e) { threw = true; }
        check("null FileStatistics -> IllegalArgumentException", threw);

        // 11. concurrency stress: 16 threads x 5000 calls
        m.reset();
        final int threads = 16, perThread = 5000;
        List<Thread> list = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            Thread th = new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    m.addFileStatistics(fs(2, 1, 1, 0, "longword", "ab"));
                    if (i % 10 == 0) m.recordFailedFile();
                }
            });
            list.add(th);
            th.start();
        }
        for (Thread th : list) th.join();
        s = m.getSnapshot();
        long n = (long) threads * perThread;
        check("concurrent: totalWords exact", s.getTotalWords() == 2 * n);
        check("concurrent: is/are exact", s.getIsCount() == n && s.getAreCount() == n);
        check("concurrent: processedFiles exact", s.getProcessedFiles() == n);
        check("concurrent: failedFiles exact",
                s.getFailedFiles() == threads * (perThread / 10));

        System.out.println("\nResult: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
