package org.example.service;

import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;

@Service
public class FileService {
    private static final Path HISTORY_FILE = Paths.get("commands_history.txt");

    public FileService() {
        try {
            if (Files.notExists(HISTORY_FILE)) {
                Files.createFile(HISTORY_FILE);
            }
        } catch (IOException e) {
            System.err.println("Error with create file: " + e.getMessage());
        }
    }

    public void saveCommand(String commandLine) {
        try {
            Files.writeString(HISTORY_FILE, commandLine + System.lineSeparator(),
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            // Ошибка записи логируется, но не прерывает работу программы
            System.err.println("Error with save file: " + e.getMessage());
        }
    }

    public List<String> getHistory() {
        try {
            if (Files.exists(HISTORY_FILE)) {
                return Files.readAllLines(HISTORY_FILE);
            }
            return Collections.emptyList();
        } catch (IOException e) {
            System.err.println("Error : " + e.getMessage());
            return Collections.emptyList();
        }
    }
}