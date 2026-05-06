package com.logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileLogStrategy implements LogStrategy {
    private final String filePath;

    public FileLogStrategy(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void writeLog(String msg) {
        try {
            String content = msg != null ? msg : "";
            Files.writeString(Path.of(filePath), content + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
