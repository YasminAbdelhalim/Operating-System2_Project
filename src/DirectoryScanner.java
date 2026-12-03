import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class DirectoryScanner {

    
    public List<File> scanDirectory(
            String directoryPath,
            boolean includeSubdirectories) {

        List<File> txtFiles = new ArrayList<>();

        // validate the input
        if (directoryPath == null || directoryPath.isBlank()) {
            return txtFiles;
        }

        Path root = new File(directoryPath).toPath()
                .toAbsolutePath()
                .normalize();

        // validate the selected directory
        if (!Files.exists(root)
                || !Files.isDirectory(root)
                || !Files.isReadable(root)) {
            return txtFiles;
        }

        // scan the directory
        int maxDepth = includeSubdirectories
                ? Integer.MAX_VALUE
                : 1;

        try {
            Files.walkFileTree(
                    root,
                    java.util.EnumSet.noneOf(
                            java.nio.file.FileVisitOption.class),
                    maxDepth,
                    new SimpleFileVisitor<Path>() {

                        @Override
                        public FileVisitResult visitFile(
                                Path file,
                                BasicFileAttributes attributes) {

                            String fileName = file.getFileName()
                                    .toString()
                                    .toLowerCase(Locale.ROOT);

                            if (attributes.isRegularFile()
                                    && fileName.endsWith(".txt")
                                    && Files.isReadable(file)) {

                                txtFiles.add(file.toFile());
                            }

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFileFailed(
                                Path file,
                                IOException exception) {

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult preVisitDirectory(
                                Path directory,
                                BasicFileAttributes attributes) {

                            return FileVisitResult.CONTINUE;
                        }
                    });

        } catch (IOException exception) {
            System.err.println("Error scanning directory: "
                    + exception.getMessage());
        }

        // keep the result order consistent
        txtFiles.sort(
                Comparator.comparing(File::getAbsolutePath)
        );

        return txtFiles;
    }
}