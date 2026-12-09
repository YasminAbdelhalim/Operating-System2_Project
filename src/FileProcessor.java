package com.mycompany.wordstatisticsgui;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileProcessor {

    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}\\p{N}]+");

    public FileStatistics processFile(File file)
            throws IOException {

        if (file == null) {
            throw new IllegalArgumentException("File must not be null");
        }

        if (!file.isFile() || !Files.isReadable(file.toPath())) {
            throw new IOException("File is not readable: " + file.getAbsolutePath());
        }

        String content = Files.readString(file.toPath(),StandardCharsets.UTF_8);
        Matcher matcher = WORD_PATTERN.matcher(content);

        int totalWords = 0;
        int isCount = 0;
        int areCount = 0;
        int youCount = 0;

        String longestWord = "";
        String shortestWord = "";

        while (matcher.find()) {

            String word = matcher.group();
            String lowerWord = word.toLowerCase(Locale.ROOT);

            totalWords++;

            if (lowerWord.equals("is")) {
                isCount++;
            }

            if (lowerWord.equals("are")) {
                areCount++;
            }

            if (lowerWord.equals("you")) {
                youCount++;
            }

            if (longestWord.isEmpty()|| word.length() > longestWord.length()) {
                longestWord = word;
            }

            if (shortestWord.isEmpty() || word.length() < shortestWord.length()) {
                shortestWord = word;
            }
        }

        return new FileStatistics(totalWords,isCount,areCount,youCount,longestWord,shortestWord);
    }
}
