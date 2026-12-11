import java.util.Locale;

/**
 * Thread safety: every public method is synchronized on this object, so the
 * worker threads can call it at the same time without race conditions, and
 * every returned DirectoryStatistics is an immutable, consistent snapshot.
 *
 * Words are compared using the agreed rule (README 7.4 / 14.4):
 *   - lowercase (Locale.ROOT)
 *   - longest = max length, shortest = min length
 *   - on equal length the alphabetically first word wins
 *   - "" (empty string) means "no valid word yet"
 */
public class StatisticsManager {

    // ----- aggregate state (guarded by "this") -----
    private long totalWords;
    private long isCount;
    private long areCount;
    private long youCount;
    private String longestWord = "";
    private String shortestWord = "";
    private int processedFiles;
    private int failedFiles;

    /**
     * Adds one successfully processed file to the aggregate.
     * Counts the file's numbers once and increments processedFiles once.
     * An empty file still counts as processed but changes nothing else.
     *
     * @return immutable snapshot after the update
     */
    public synchronized DirectoryStatistics addFileStatistics(
            FileStatistics statistics) {

        if (statistics == null) {
            throw new IllegalArgumentException(
                    "FileStatistics must not be null");
        }

        totalWords += statistics.getTotalWords();
        isCount += statistics.getIsCount();
        areCount += statistics.getAreCount();
        youCount += statistics.getYouCount();

        String fileLongest = normalize(statistics.getLongestWord());
        String fileShortest = normalize(statistics.getShortestWord());

        if (!fileLongest.isEmpty() && isBetterLongest(fileLongest, longestWord)) {
            longestWord = fileLongest;
        }

        if (!fileShortest.isEmpty() && isBetterShortest(fileShortest, shortestWord)) {
            shortestWord = fileShortest;
        }

        processedFiles++;
        return buildSnapshot();
    }

    /**
     * Records a file that could not be processed (failedFiles + 1).
     *
     * @return immutable snapshot after the update
     */
    public synchronized DirectoryStatistics recordFailedFile() {
        failedFiles++;
        return buildSnapshot();
    }

    /**
     * @return a new immutable snapshot of the current aggregate state
     */
    public synchronized DirectoryStatistics getSnapshot() {
        return buildSnapshot();
    }

    /**
     * Clears everything. Must be called before each new processing run.
     */
    public synchronized void reset() {
        totalWords = 0;
        isCount = 0;
        areCount = 0;
        youCount = 0;
        longestWord = "";
        shortestWord = "";
        processedFiles = 0;
        failedFiles = 0;
    }

    // ----- private helpers (always called while holding the lock) -----

    private DirectoryStatistics buildSnapshot() {
        return new DirectoryStatistics(
                totalWords,
                isCount,
                areCount,
                youCount,
                longestWord,
                shortestWord,
                processedFiles,
                failedFiles);
    }

    private static String normalize(String word) {
        return word == null ? "" : word.toLowerCase(Locale.ROOT);
    }

    /** candidate is better if longer, or same length and alphabetically first. */
    private static boolean isBetterLongest(String candidate, String current) {
        if (current.isEmpty()) {
            return true;
        }
        if (candidate.length() != current.length()) {
            return candidate.length() > current.length();
        }
        return candidate.compareTo(current) < 0;
    }

    /** candidate is better if shorter, or same length and alphabetically first. */
    private static boolean isBetterShortest(String candidate, String current) {
        if (current.isEmpty()) {
            return true;
        }
        if (candidate.length() != current.length()) {
            return candidate.length() < current.length();
        }
        return candidate.compareTo(current) < 0;
    }
}
