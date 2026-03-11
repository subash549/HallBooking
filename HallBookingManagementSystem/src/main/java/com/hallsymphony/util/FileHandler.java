package com.hallsymphony.util;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String DATA_DIRECTORY = "resources/data/";

    static {
        ensureDataDirectoryExists();
    }

    public static void ensureDataDirectoryExists() {
        File directory = new File(DATA_DIRECTORY);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    public static List<String> readFromFile(String fileName) {
        List<String> lines = new ArrayList<>();
        Path filePath = Paths.get(DATA_DIRECTORY + fileName);

        try {
            if (Files.exists(filePath)) {
                lines = Files.readAllLines(filePath);
            }
        } catch (IOException e) {
            System.err.println("Error reading from file: " + fileName);
            e.printStackTrace();
        }

        return lines;
    }

    public static boolean writeToFile(String fileName, String data, boolean append) {
        Path filePath = Paths.get(DATA_DIRECTORY + fileName);

        try {
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(filePath,
                    append ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE)) {
                writer.write(data);
                writer.newLine();
                return true;
            }
        } catch (IOException e) {
            System.err.println("Error writing to file: " + fileName);
            e.printStackTrace();
            return false;
        }
    }

    public static boolean writeToFile(String fileName, List<String> data, boolean append) {
        Path filePath = Paths.get(DATA_DIRECTORY + fileName);

        try {
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(filePath,
                    append ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE)) {
                for (String line : data) {
                    writer.write(line);
                    writer.newLine();
                }
                return true;
            }
        } catch (IOException e) {
            System.err.println("Error writing to file: " + fileName);
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isFileEmpty(String fileName) {
        Path filePath = Paths.get(DATA_DIRECTORY + fileName);

        try {
            if (Files.exists(filePath)) {
                return Files.size(filePath) == 0;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return true;
    }
}