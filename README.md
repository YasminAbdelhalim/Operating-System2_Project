# Word Statistics Analyzer

## Operating Systems 2 — Project #2

A multithreaded Java desktop application that scans a selected directory for text files, processes them using worker threads, calculates word statistics, and displays the results through a graphical user interface (GUI) with real-time updates.

---

## 1. Project Overview

The Word Statistics Analyzer processes `.txt` files located in a user-selected directory.

The application provides:

- Directory selection through a GUI.
- An option to include or exclude subdirectories.
- Automatic detection of text files.
- Multithreaded file processing.
- Word statistics for each individual file.
- Aggregated statistics for the entire directory.
- Real-time progress and statistics updates.
- Thread-safe aggregation of shared statistics.

### Statistics Calculated

For each text file and for the entire directory, the application calculates:

| Statistic | Description |
|---|---|
| Total Words | Total number of valid words |
| Is Count | Number of occurrences of the exact word `is` |
| Are Count | Number of occurrences of the exact word `are` |
| You Count | Number of occurrences of the exact word `you` |
| Longest Word | The longest valid word |
| Shortest Word | The shortest valid word |

---

## 2. Project Requirements

The application must follow these requirements:

1. The user selects a directory through the GUI.
2. The application searches for all `.txt` files in that directory.
3. The user can choose whether subdirectories should be included.
4. The Main Thread identifies the text files.
5. The application displays the detected file names in the GUI.
6. Each Worker Thread processes one or more text files.
7. The number of worker threads is based on the number of available processors (CPU cores).
8. Each worker thread sends updates to the GUI.
9. Statistics are updated in real time while processing.
10. Shared statistics must be synchronized to prevent race conditions.

---

## 3. System Architecture

The application follows a modular architecture in which each component has a clearly defined responsibility.

### Processing Workflow

1. **MainFrame:** The user selects a directory and chooses whether to include subdirectories.
2. **DirectoryScanner:** Scans the selected directory and returns the list of TXT files.
3. **ThreadManager:** Receives the list of files and distributes processing tasks among worker threads.
4. **FileProcessor:** Processes each file and calculates its individual statistics.
5. **StatisticsManager:** Safely aggregates the statistics from processed files.
6. **ProcessingListener:** Communicates processing results and progress updates to the GUI.
7. **MainFrame:** Displays individual file statistics, directory statistics, and processing progress.

### Architecture Diagram

```text
                   MainFrame (GUI)
                         |
                         v
                  DirectoryScanner
                         |
                    List<File>
                         |
                         v
                   ThreadManager
                         |
              +----------+----------+
              |                     |
              v                     v
          Worker 1              Worker 2
              |                     |
              v                     v
         FileProcessor         FileProcessor
              |                     |
              v                     v
        FileStatistics        FileStatistics
              |                     |
              +----------+----------+
                         |
                         v
                 StatisticsManager
                         |
                         v
                DirectoryStatistics
                         |
                         v
                ProcessingListener
                         |
                         v
                   MainFrame (GUI)
```

---

## 4. Team Responsibilities

Each team member is responsible for specific files and must follow the agreed interfaces.

| Team Member | Responsibility | Assigned Files |
|---|---|---|
| Yasmin Abdelhalim | Directory Scanner | `DirectoryScanner.java` |
| Hassan Mohamed | Thread Manager | `ThreadManager.java` |
| Amira Ali | File Processor | `FileProcessor.java` |
| Salma Elfawwal | Statistics & Synchronization | `StatisticsManager.java` |
| Menna Omer | GUI Development | `MainFrame.java` |
| Nourhan Anwer | Integration, Testing & Documentation | `Main.java`, shared models, tests, README |

### Shared Components

The following shared components are maintained by Nourhan Anwer:

- `FileStatistics.java`
- `DirectoryStatistics.java`
- `ProcessingListener.java`

These components define the communication contracts between the other modules.

---

## 5. Final Integration Contracts

The following method signatures and data structures are the agreed interfaces between project components.

All team members must use these interfaces when implementing their assigned components.

### 5.1 DirectoryScanner — Yasmin Abdelhalim

**Responsibility:**

- Validate the selected directory.
- Search for `.txt` files.
- Support optional recursive scanning.
- Return the detected files without reading their contents.

**Method Signature:**

```java
public List<File> scanDirectory(
    String directoryPath,
    boolean includeSubdirectories
);
```

**Input:**

- `directoryPath`: The selected directory path.
- `includeSubdirectories`: Whether subdirectories should be scanned.

**Output:**

- A list of matching TXT files.

**Restrictions:**

- Must not read file contents.
- Must not calculate word statistics.
- Must not create or manage threads.
- Must not update GUI components.

---

### 5.2 FileProcessor — Amira Ali

**Responsibility:**

Process one text file and calculate its individual word statistics.

**Method Signature:**

```java
public FileStatistics processFile(File file)
    throws IOException;
```

**Input:**

- A single text file.

**Output:**

A `FileStatistics` object containing:

- Total words.
- `is` count.
- `are` count.
- `you` count.
- Longest word.
- Shortest word.

**Restrictions:**

- Must process one file per method call.
- Must not create or manage worker threads.
- Must not update shared directory statistics.
- Must not update GUI components.

---

### 5.3 ThreadManager — Hassan Mohamed

**Responsibility:**

- Manage the worker thread pool.
- Distribute files among worker threads.
- Execute file-processing tasks.
- Coordinate progress updates.
- Report successful and failed file processing.
- Support processing cancellation and shutdown.

**Constructor:**

```java
public ThreadManager(
    FileProcessor fileProcessor,
    StatisticsManager statisticsManager
);
```

**Methods:**

```java
public void processFiles(
    List<File> files,
    ProcessingListener listener
);

public void cancelProcessing();

public void shutdown();
```

**Thread Count:**

The number of worker threads must be based on the number of available processors.

```java
int numberOfThreads =
    Runtime.getRuntime().availableProcessors();
```

A worker thread processes one or more files depending on the workload.

**Restrictions:**

- Must not modify GUI components directly.
- Must use `FileProcessor` to process files.
- Must use `StatisticsManager` to update aggregated statistics.
- Must notify the GUI through `ProcessingListener`.

---

### 5.4 StatisticsManager — Salma Elfawwal

**Responsibility:**

Maintain and synchronize directory-level statistics.

**Methods:**

```java
public synchronized DirectoryStatistics addFileStatistics(
    FileStatistics statistics
);

public synchronized DirectoryStatistics recordFailedFile();

public synchronized DirectoryStatistics getSnapshot();

public synchronized void reset();
```

**Responsibilities:**

- Aggregate word counts from successfully processed files.
- Update the longest and shortest words for the directory.
- Track successfully processed files.
- Track failed files.
- Provide consistent snapshots of the current statistics.

**Synchronization Rules:**

- All modifications to shared statistics must be synchronized.
- Worker threads must not modify shared totals directly.
- Returned directory statistics must be consistent snapshots.

---

### 5.5 GUI — Menna Omer

**Responsibility:**

Develop the graphical user interface using Java Swing.

**GUI Input:**

- Directory path.
- Browse button.
- Checkbox to include subdirectories.
- Start Processing button.

**GUI Output:**

A table displaying:

| Column | Description |
|---|---|
| File Name | Name of the processed file |
| #Words | Total words in the file |
| #is | Occurrences of `is` |
| #are | Occurrences of `are` |
| #you | Occurrences of `you` |
| Longest | Longest word in the file |
| Shortest | Shortest word in the file |

The GUI must also display:

- Longest word in the directory.
- Shortest word in the directory.
- Processing progress.
- Processing completion status.
- Processing errors when applicable.

**Required GUI Behavior:**

- Display detected file names.
- Update statistics in real time.
- Reflect processing progress.
- Keep the interface responsive during processing.

**Swing Threading Rule:**

All Swing component updates must be performed on the Event Dispatch Thread (EDT).

Use `SwingUtilities.invokeLater()` when updates originate from worker threads.

---

### 5.6 Integration, Testing & Documentation — Nourhan Anwer

**Responsibility:**

- Create and maintain shared data models.
- Create the processing listener interface.
- Integrate all project components.
- Implement the main application entry point.
- Test the complete application.
- Maintain project documentation.

---

## 6. Shared Data Models

### 6.1 FileStatistics

Represents the statistics of one processed file.

**Fields:**

```java
private final File file;
private final long totalWords;
private final long isCount;
private final long areCount;
private final long youCount;
private final String longestWord;
private final String shortestWord;
```

**Constructor:**

```java
public FileStatistics(
    File file,
    long totalWords,
    long isCount,
    long areCount,
    long youCount,
    String longestWord,
    String shortestWord
);
```

**Required Getters:**

```java
public File getFile();

public long getTotalWords();

public long getIsCount();

public long getAreCount();

public long getYouCount();

public String getLongestWord();

public String getShortestWord();
```

The object must be immutable after construction.

### 6.2 DirectoryStatistics

Represents the aggregated statistics of all processed files.

**Fields:**

```java
private final long totalWords;
private final long isCount;
private final long areCount;
private final long youCount;
private final String longestWord;
private final String shortestWord;
private final int processedFiles;
private final int failedFiles;
```

**Required Getters:**

```java
public long getTotalWords();

public long getIsCount();

public long getAreCount();

public long getYouCount();

public String getLongestWord();

public String getShortestWord();

public int getProcessedFiles();

public int getFailedFiles();
```

The object must be immutable and represent a consistent snapshot of the directory statistics.

### 6.3 ProcessingListener

Defines how processing updates are communicated to the GUI.

**Interface:**

```java
public interface ProcessingListener {

    void onFileProcessed(
        FileStatistics fileStatistics,
        DirectoryStatistics directoryStatistics,
        int completedFiles,
        int totalFiles
    );

    void onFileFailed(
        File file,
        String errorMessage,
        int completedFiles,
        int totalFiles
    );

    void onAllCompleted();
}
```

The listener must be used to communicate results and progress without directly coupling the ThreadManager to Swing components.

---

## 7. Final Word Counting Rules

The following rules define how words are identified and counted.

All team members must implement and follow the same rules.

### 7.1 English-Only Words

Only English letters (`A-Z`) are considered valid word characters.

Characters outside this range separate words.

Examples:

| Input | Result |
|---|---|
| `Hello` | `hello` |
| `HELLO` | `hello` |
| `Hello123` | `hello` |
| `Hello,World` | `hello`, `world` |
| `Hello-world` | `hello`, `world` |
| `123` | Not a word |
| `Hello!` | `hello` |

### 7.2 Case-Insensitive Counting

Words are counted without distinguishing between uppercase and lowercase letters.

For example:

```text
IS Is is
```

Result:

```text
is = 3
```

### 7.3 Whole-Word Matching

The words `is`, `are`, and `you` must be counted as exact whole words only.

Examples:

| Word | Counted As |
|---|---|
| `is` | is |
| `IS` | is |
| `are` | are |
| `you` | you |
| `your` | Not you |
| `area` | Not are |
| `island` | Not is |

### 7.4 Longest and Shortest Words

- Longest and shortest words must use the same English-only word definition.
- If multiple words have the same length, select the alphabetically first word.
- If a file contains no valid words, both values must be empty strings.

### 7.5 Encoding

Text files must be read using UTF-8 encoding.

### 7.6 Empty Files

An empty file must return:

- Total words: `0`
- `is` count: `0`
- `are` count: `0`
- `you` count: `0`
- Longest word: `""`
- Shortest word: `""`

---

## 8. Synchronization and Error Handling Rules

The following rules must be respected throughout the implementation.

1. Only `StatisticsManager` is responsible for modifying aggregated directory statistics.
2. All shared statistics modifications must be thread-safe.
3. Each worker thread processes files through `FileProcessor`.
4. GUI components must only be updated on the Swing EDT.
5. A failure in one file must not stop the processing of other files.
6. Failed files must be reported and counted.
7. Progress must be updated as files are completed, including failed files.
8. Statistics must be reset before starting a new processing run.
9. Worker threads must be properly shut down when processing is finished or cancelled.
10. Each file must be processed only once per processing run.

---

## 9. Project Directory Structure

The agreed project structure is:

```text
Operating-System2_Project/
│
├── src/
│   ├── Main.java
│   ├── DirectoryScanner.java
│   ├── ThreadManager.java
│   ├── FileProcessor.java
│   ├── StatisticsManager.java
│   ├── FileStatistics.java
│   ├── DirectoryStatistics.java
│   ├── ProcessingListener.java
│   └── MainFrame.java
│
├── tests/
│
├── README.md
│
└── .gitignore
```

All Java source files are located directly inside `src` and use the default package unless the entire team agrees to a coordinated package structure change.

---

## 10. Git Workflow and Collaboration Rules

To prevent conflicts and protect each team member's work, the following workflow must be followed.

### Branch Naming

Each team member works on a separate feature branch.

Suggested branch names:

```text
feature/directory-scanner
feature/thread-manager
feature/file-processor
feature/statistics-sync
feature/gui
feature/integration-tests-docs
```

### Development Workflow

Before starting work:

```bash
git switch main
git pull origin main
git switch -c feature/your-feature-name
```

After completing changes:

```bash
git status
git add path/to/your-file.java
git commit -m "Describe your changes"
git push -u origin feature/your-feature-name
```

Create a Pull Request from the feature branch into `main`.

### Collaboration Rules

1. No direct commits to `main`.
2. Each member is responsible for their assigned files.
3. Do not modify another member's files without coordination.
4. Shared files must have one designated owner.
5. All team members must follow the approved integration contracts.
6. Changes to shared method signatures or data models require team approval.
7. Pull Requests must be reviewed before merging.
8. Do not use force push on shared branches.
9. Pull the latest `main` before starting new work.
10. Resolve integration issues with the responsible file owner.

---

## 11. Testing Checklist

The complete application must be tested against the following scenarios.

### Directory Scanning

- [ ] Scan a directory containing multiple TXT files.
- [ ] Ignore non-TXT files.
- [ ] Scan only the selected directory when subdirectories are disabled.
- [ ] Scan nested directories when subdirectories are enabled.
- [ ] Handle invalid directory paths.

### File Processing

- [ ] Count total words correctly.
- [ ] Count `is`, `are`, and `you` correctly.
- [ ] Handle uppercase and lowercase words.
- [ ] Avoid counting substrings.
- [ ] Handle punctuation, digits, and symbols.
- [ ] Calculate the longest word correctly.
- [ ] Calculate the shortest word correctly.
- [ ] Handle empty files.
- [ ] Handle unreadable files.

### Multithreading

- [ ] Use a worker thread pool based on available processors.
- [ ] Process multiple files concurrently.
- [ ] Ensure each file is processed only once.
- [ ] Verify thread-safe statistics aggregation.
- [ ] Verify correct progress updates.
- [ ] Verify that one failed file does not stop other workers.

### GUI

- [ ] Browse and select a directory.
- [ ] Enable or disable subdirectory scanning.
- [ ] Display detected file names.
- [ ] Display per-file statistics.
- [ ] Display directory-level statistics.
- [ ] Update results in real time.
- [ ] Keep the interface responsive.
- [ ] Display processing completion and errors.

### Integration

- [ ] All components use the approved method signatures.
- [ ] Shared models are consistent across components.
- [ ] Listener callbacks correctly communicate updates.
- [ ] Directory statistics match the sum of successfully processed files.
- [ ] The complete application runs successfully from `Main.java`.

---

## 12. Final Team Agreement

This document is the central integration reference for the project.

All team members must review and approve:

- Their assigned responsibilities.
- Their class and method signatures.
- Shared data models.
- Word counting rules.
- Synchronization and communication rules.
- Git collaboration workflow.

After team approval, these contracts become the agreed implementation standard.

Any proposed changes affecting shared interfaces, data models, or component communication must be discussed and approved by all affected team members before implementation.

**The goal is to allow every team member to work independently while ensuring that all components integrate into one consistent application.**

---

## 13. Technologies

- Java
- Java Swing
- Java Multithreading
- Java File I/O
- Git
- GitHub

---

**Project:** Operating Systems 2 — Project #2  
**Title:** Word Statistics Analyzer  
**University:** Capital University  
**Faculty:** Faculty of Computing and Artificial Intelligence