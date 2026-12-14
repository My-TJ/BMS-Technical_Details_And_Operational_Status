package com.ictuniversity.busmanagement.group2.app;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Central application configuration for data storage. */
public class AppConfig {
    public static final String DATA_FILE_NAME = "buses.json";
    public static final String DATE_FORMAT = "dd/MM/yyyy";

    public static Path getDataFilePath() {
        return Paths.get(DATA_FILE_NAME).toAbsolutePath().normalize();
    }
}
