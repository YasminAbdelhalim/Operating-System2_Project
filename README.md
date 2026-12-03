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

The following method signatures and data structures are the required interfaces between project components.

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

The worker-pool size must be based on the number of available processors and the number of submitted files.

```java
int numberOfThreads = Math.min(
    Runtime.getRuntime().availableProcessors(),
    files.size()
);
```

If the file list is empty, no worker thread is required.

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

All fields must remain `private final`. No setters are allowed.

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

**Constructor:**

```java
public DirectoryStatistics(
    long totalWords,
    long isCount,
    long areCount,
    long youCount,
    String longestWord,
    String shortestWord,
    int processedFiles,
    int failedFiles
);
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

**Aggregation Meaning:**

- `processedFiles` counts files that completed successfully.
- `failedFiles` counts files that could not be processed.
- Word totals and longest/shortest words include successfully processed files only.
- A successfully processed empty file still increments `processedFiles`.
- An empty file contributes zero to word counts and does not change the directory's longest or shortest word.
- If no successfully processed file contains a valid word, directory longest and shortest values must be empty strings.

### 6.3 ProcessingListener

Defines how processing updates are communicated to the GUI.

**Final Interface:**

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
        DirectoryStatistics directoryStatistics,
        int completedFiles,
        int totalFiles
    );

    void onAllCompleted();
}
```

The listener must be used to communicate results and progress without directly coupling the ThreadManager to Swing components.

The `DirectoryStatistics` argument in `onFileFailed` is required so the GUI can receive the updated failed-file count and directory snapshot.

---

## 7. Final Word Counting Rules

The following rules define how words are identified and counted.

All team members must implement and follow the same rules.

### 7.1 English-Only Words

Only English letters (`A-Z`) are considered valid word characters.

The exact tokenization pattern is:

```java
[A-Za-z]+
```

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
| `don't` | `don`, `t` |
| `Hello_World` | `hello`, `world` |

### 7.2 Case-Insensitive Counting

Words are counted without distinguishing between uppercase and lowercase letters.

Every matched word must be converted to lowercase using:

```java
word.toLowerCase(Locale.ROOT);
```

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
| `younger` | Not you |

### 7.4 Longest and Shortest Words

- Longest and shortest words must use the same English-only word definition.
- All words are compared in lowercase.
- If multiple words have the same length, select the alphabetically first word using normal lexicographical order.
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
11. A file cancelled before its processing task starts is not considered a failed file.
12. A successfully processed empty file is still considered a processed file.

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

No individual member should introduce a different package structure.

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
- [ ] Handle inaccessible directories.

### File Processing

- [ ] Count total words correctly.
- [ ] Count `is`, `are`, and `you` correctly.
- [ ] Handle uppercase and lowercase words.
- [ ] Avoid counting substrings.
- [ ] Handle punctuation, digits, and symbols.
- [ ] Handle apostrophes and underscores as separators.
- [ ] Calculate the longest word correctly.
- [ ] Calculate the shortest word correctly.
- [ ] Apply alphabetical tie-breaking.
- [ ] Handle empty files.
- [ ] Handle unreadable files.
- [ ] Read files using UTF-8.

### Multithreading

- [ ] Use a worker thread pool based on available processors.
- [ ] Process multiple files concurrently.
- [ ] Ensure each file is processed only once.
- [ ] Verify thread-safe statistics aggregation.
- [ ] Verify correct progress updates.
- [ ] Verify that one failed file does not stop other workers.
- [ ] Verify cancellation behavior.
- [ ] Verify that cancelled tasks are not counted as failed files.
- [ ] Verify that completion is reported exactly once.

### GUI

- [ ] Browse and select a directory.
- [ ] Enable or disable subdirectory scanning.
- [ ] Display detected file names.
- [ ] Display per-file statistics.
- [ ] Display directory-level statistics.
- [ ] Update results in real time.
- [ ] Keep the interface responsive.
- [ ] Update Swing components only on the EDT.
- [ ] Display processing completion and errors.

### Integration

- [ ] All components use the approved method signatures.
- [ ] Shared models are consistent across components.
- [ ] Listener callbacks correctly communicate updates.
- [ ] Failure callbacks include the updated directory statistics snapshot.
- [ ] Directory statistics match the sum of successfully processed files.
- [ ] Empty input is handled correctly.
- [ ] A new run resets previous statistics and GUI data.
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
- Thread execution and cancellation behavior.
- GUI update rules.
- Git collaboration workflow.

After team approval, these contracts become the agreed implementation standard.

Any proposed changes affecting shared interfaces, data models, word tokenization, thread lifecycle, or component communication must be discussed and approved by all affected team members before implementation.

The README must be updated whenever an approved contract change is made.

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

## 14. Binding Integration Decisions

This section completes the contracts in Sections 5–8. It is part of the same project specification and must be followed by every team member.

If an earlier section is less specific or conflicts with a rule in this section, the more specific rule in this section takes precedence.

### 14.1 Package and Source-File Rules

- All Java source files must remain directly inside `src/`.
- All classes and interfaces must use the default package (no `package` declaration).
- Do not create a named package for the GUI or any other component.
- Use the standard Java imports required by each class.
- Shared class and method names must match this README exactly, including capitalization.

### 14.2 FileStatistics — Complete Contract

The constructor and getters are exactly:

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

public File getFile();
public long getTotalWords();
public long getIsCount();
public long getAreCount();
public long getYouCount();
public String getLongestWord();
public String getShortestWord();
```

All fields remain `private final`. The object must not expose setters or mutable state.

### 14.3 DirectoryStatistics — Complete Contract

The constructor is:

```java
public DirectoryStatistics(
    long totalWords,
    long isCount,
    long areCount,
    long youCount,
    String longestWord,
    String shortestWord,
    int processedFiles,
    int failedFiles
);
```

Required getters:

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

All fields must be `private final`. The object is an immutable snapshot. It must not contain references to mutable aggregation collections.

### 14.4 StatisticsManager — Exact Behavior

The public methods are:

```java
public synchronized DirectoryStatistics addFileStatistics(
    FileStatistics statistics
);

public synchronized DirectoryStatistics recordFailedFile();

public synchronized DirectoryStatistics getSnapshot();

public synchronized void reset();
```

Rules:

1. `addFileStatistics` adds the supplied file's counts exactly once and increments `processedFiles` once.
2. `recordFailedFile` increments `failedFiles` once and returns the updated immutable snapshot.
3. `getSnapshot` returns a new immutable snapshot of the current aggregate state.
4. `reset` clears all counts, word values, and file counters before a new run.
5. The manager is the only component allowed to mutate directory-level aggregate state.
6. The manager compares words using the same case-normalized English-only rule used by FileProcessor. When lengths are equal, the alphabetically first lowercase word is selected.
7. Do not add the same file's result more than once. ThreadManager is responsible for submitting each input file once per run.

### 14.5 ProcessingListener — Final Callback Signatures

Use this exact interface:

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
        DirectoryStatistics directoryStatistics,
        int completedFiles,
        int totalFiles
    );

    void onAllCompleted();
}
```

Callback rules:

- `onFileProcessed` is called once for each successfully processed file, after its result has been added to StatisticsManager.
- `onFileFailed` is called once for each file that fails, after `recordFailedFile()` has updated the aggregate snapshot.
- `completedFiles` counts finished attempts: successful plus failed files. It does not count files that are still running or have been cancelled before processing.
- `totalFiles` is the number of files submitted for that run.
- `onAllCompleted` is called exactly once after all submitted tasks have either finished or been cancelled and the run has settled. It is also called when the submitted list is empty.
- The listener must not assume callbacks arrive in file-list order because workers run concurrently.

### 14.6 ThreadManager — Execution and Lifecycle Rules

The constructor and public methods are:

```java
public ThreadManager(
    FileProcessor fileProcessor,
    StatisticsManager statisticsManager
);

public void processFiles(
    List<File> files,
    ProcessingListener listener
);

public void cancelProcessing();

public void shutdown();
```

Execution rules:

1. `processFiles` starts processing asynchronously and returns without waiting for all files to finish.
2. The worker-pool size is `min(Runtime.getRuntime().availableProcessors(), files.size())` when the list is not empty. If the list is empty, no worker thread is required.
3. Each file in the supplied list is submitted exactly once during that run.
4. Each worker calls `FileProcessor.processFile(file)` for its assigned file.
5. After a successful result, ThreadManager calls `StatisticsManager.addFileStatistics(result)` and then invokes `onFileProcessed` with the returned snapshot.
6. If processing throws an `IOException` or another file-specific exception, ThreadManager records the failure using `recordFailedFile()` and invokes `onFileFailed`. One file failure must not stop other files.
7. ThreadManager must not update Swing components or calculate statistics itself.
8. Do not run two processing runs concurrently on the same ThreadManager instance. A new run may start only after the previous run has settled.
9. The listener must be non-null. The supplied file list must be treated as input for that run and must not be modified by ThreadManager.
10. After all tasks settle, invoke `onAllCompleted` exactly once.

**Cancellation and shutdown:**

- `cancelProcessing` requests cancellation of the current run and prevents queued, not-yet-started tasks from beginning where possible.
- A task already reading a file may finish if it cannot be interrupted safely.
- A task cancelled before it starts is not a failed file and does not increment `failedFiles`.
- Cancelled-before-start tasks do not increment `completedFiles`.
- `onAllCompleted` is still invoked once after the run has settled.
- `shutdown` releases the executor resources and prevents new processing runs. It must not be used as a substitute for the normal completion callback.

### 14.7 FileProcessor — Exact Word-Tokenization Rule

FileProcessor must read text using UTF-8 and identify words using the regular-expression pattern:

```java
[A-Za-z]+
```

For each match:

- Convert the word to lowercase using `Locale.ROOT` before comparison and before storing longest/shortest values.
- Increment total words once.
- Increment the relevant special-word count only when the complete matched token equals `is`, `are`, or `you`.
- Punctuation, whitespace, digits, underscores, and all non-English letters act as separators; they are not part of a word.
- For equal-length longest or shortest candidates, choose the alphabetically first lowercase word using normal lexicographical order.

This tokenization rule is authoritative for total words, special-word counts, and longest/shortest calculations.

### 14.8 GUI and Event Dispatch Thread Rules

- The GUI communicates with ThreadManager through the ProcessingListener contract; ThreadManager must not depend on or call MainFrame directly.
- The listener implementation must forward every Swing component update to the Event Dispatch Thread using `SwingUtilities.invokeLater` or an equivalent EDT-safe mechanism.
- File rows are updated from `onFileProcessed`; failures are shown from `onFileFailed`.
- Directory summary values and progress are refreshed from the snapshot and progress arguments supplied by each callback.
- The GUI must remain responsive while scanning and processing. Swing components must never be updated directly from worker threads.
- The selected directory's detected file names must be displayed before or as processing begins, as required by the project brief.

### 14.9 Empty Input, Invalid Directory, and Run Reset

- If DirectoryScanner returns an empty list, the GUI must display an appropriate message and the run must finish without creating worker threads.
- DirectoryScanner's existing public method returns an empty list when the supplied path is null, blank, invalid, not a directory, or inaccessible. It does not throw an exception for these validation cases.
- Before a new processing run, the coordinator must call `StatisticsManager.reset()` and clear the previous run's GUI rows and progress.
- A new run must not begin while another run on the same ThreadManager is active.
- Each run starts its progress counters at zero.

### 14.10 Ownership and Change-Control Rules

The file ownership table in Section 4 is authoritative:

- Yasmin: `DirectoryScanner.java`
- Hassan: `ThreadManager.java`
- Amira: `FileProcessor.java`
- Salma: `StatisticsManager.java`
- Menna: `MainFrame.java`
- Nourhan: `Main.java`, `FileStatistics.java`, `DirectoryStatistics.java`, `ProcessingListener.java`, integration tests, and README

Only the assigned owner edits their assigned implementation file. If another member finds a defect, they report it to the owner instead of independently editing that file.

Any change to a public constructor, method signature, callback, shared model field, tokenization rule, or component responsibility requires agreement from all affected team members before code is changed. The README must be updated in the same agreed change so it remains the single source of truth.

---

## 15. Contract Compliance Checklist

Before marking a component ready for integration, its owner must verify:

- [ ] The class name, constructor, and public method signatures match this README exactly.
- [ ] The class is in `src/` and uses the default package.
- [ ] The component performs only its assigned responsibility.
- [ ] Inputs, outputs, exceptions, and edge cases follow the documented rules.
- [ ] Shared data is passed through the documented model objects.
- [ ] No component directly modifies another component's private state or owned files.
- [ ] The component compiles with the shared model/interface contracts.
- [ ] Its owner has tested the required success and failure cases.

The integration owner must verify that all components compile and work together against these contracts before the project is considered complete.

---

**Project:** Operating Systems 2 — Project #2  
**Title:** Word Statistics Analyzer  
**University:** Capital University  
**Faculty:** Faculty of Computing and Artificial Intelligence
