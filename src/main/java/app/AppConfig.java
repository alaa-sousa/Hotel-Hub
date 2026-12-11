package app;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import exception.HotelException;

public class AppConfig {

    private final Properties properties = new Properties();

    public static AppConfig load(String fileName) {
        AppConfig config = new AppConfig();
        Path file = Path.of(fileName);
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    config.properties.load(reader);
                }
            } else {
                try (InputStream in = AppConfig.class.getResourceAsStream("/" + fileName)) {
                    if (in != null) {
                        config.properties.load(in);
                    }
                }
            }
        } catch (IOException e) {
            throw new HotelException("Cannot read " + fileName + ": " + e.getMessage());
        }
        return config;
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }

    public static List<String> readLines(String fileName) {
        Path file = Path.of(fileName);
        try {
            if (Files.exists(file)) {
                return Files.readAllLines(file, StandardCharsets.UTF_8);
            }
            try (InputStream in = AppConfig.class.getResourceAsStream("/" + fileName)) {
                if (in == null) {
                    throw new HotelException("File not found: " + fileName);
                }
                String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                return new ArrayList<>(text.lines().toList());
            }
        } catch (IOException e) {
            throw new HotelException("Cannot read " + fileName + ": " + e.getMessage());
        }
    }
}
