package com.ictuniversity.busmanagement.group2.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Member 1 scaffold: timestamped backup creation before destructive persistence writes.
 */
public class BackupService {
    /**
     * Creates a timestamped {@code .bak} copy of the given source file in the same directory.
     *
     * @param source path to the existing file to back up
     * @return the path to the created backup file
     * @throws IOException if the source file does not exist or copying fails
     */
    public Path createBackup(Path source) throws IOException {
        if (!Files.exists(source)) {
            throw new IOException("Cannot back up missing file: " + source);
        }
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path backup = source.resolveSibling(source.getFileName() + "." + timestamp + ".bak");
        Files.copy(source, backup, StandardCopyOption.REPLACE_EXISTING);
        return backup;
    }
}
