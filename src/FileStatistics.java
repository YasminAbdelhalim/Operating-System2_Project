package com.mycompany.wordstatisticsgui;

public class FileStatistics {

    private final int totalWords;
    private final int isCount;
    private final int areCount;
    private final int youCount;

    private final String longestWord;
    private final String shortestWord;

    public FileStatistics(
            int totalWords,
            int isCount,
            int areCount,
            int youCount,
            String longestWord,
            String shortestWord) {

        this.totalWords = totalWords;
        this.isCount = isCount;
        this.areCount = areCount;
        this.youCount = youCount;
        this.longestWord = longestWord;
        this.shortestWord = shortestWord;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public int getIsCount() {
        return isCount;
    }

    public int getAreCount() {
        return areCount;
    }

    public int getYouCount() {
        return youCount;
    }

    public String getLongestWord() {
        return longestWord;
    }

    public String getShortestWord() {
        return shortestWord;
    }
}
