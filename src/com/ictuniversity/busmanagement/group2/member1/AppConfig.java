package com.ictuniversity.busmanagement.group2.app;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Central application configuration for data storage. */
public class AppConfig {
    /** Default JSON data file name for bus and maintenance records. */
    public static final String DATA_FILE_NAME = "buses.json";
    /** Standard date format pattern used across the application. */
    public static final String DATE_FORMAT = "dd/MM/yyyy";

    /**
     * Returns the normalized absolute path to the primary data file.
     *
     * @return the resolved {@link Path} to the JSON data file
     */
    public static Path getDataFilePath() {
        return Paths.get(DATA_FILE_NAME).toAbsolutePath().normalize();
    }
}
