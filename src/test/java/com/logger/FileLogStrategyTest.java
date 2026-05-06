package com.logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileLogStrategyTest {

    @TempDir
    Path tempDir;

    private Path tempFile;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = tempDir.resolve("test-log.txt");
        Files.createFile(tempFile);
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void constructorShouldAcceptValidFilePath() {
        String filePath = tempFile.toString();
        FileLogStrategy strategy = new FileLogStrategy(filePath);
        assertNotNull(strategy);
    }

    @Test
    void constructorShouldAcceptNullFilePath() {
        FileLogStrategy strategy = new FileLogStrategy(null);
        assertNotNull(strategy);
    }

    @Test
    void writeLogWithValidMessageShouldAppendToFile() throws IOException {
        String message = "Test log message";
        FileLogStrategy strategy = new FileLogStrategy(tempFile.toString());
        strategy.writeLog(message);
        String content = Files.readString(tempFile);
        assertTrue(content.contains(message));
    }

    @Test
    void writeLogShouldAppendMultipleMessagesSequentially() throws IOException {
        FileLogStrategy strategy = new FileLogStrategy(tempFile.toString());
        strategy.writeLog("First message");
        strategy.writeLog("Second message");
        String content = Files.readString(tempFile);
        assertTrue(content.contains("First message"));
        assertTrue(content.contains("Second message"));
    }

    @Test
    void writeLogWithEmptyMessageShouldNotThrow() {
        FileLogStrategy strategy = new FileLogStrategy(tempFile.toString());
        assertDoesNotThrow(() -> strategy.writeLog(""));
    }

    @Test
    void writeLogWithNullMessageShouldNotThrow() {
        FileLogStrategy strategy = new FileLogStrategy(tempFile.toString());
        assertDoesNotThrow(() -> strategy.writeLog(null));
    }

    @Test
    void writeLogToInvalidPathShouldThrowUncheckedIOException() {
        String invalidPath = "/nonexistent/deeply/nested/path/log.txt";
        FileLogStrategy strategy = new FileLogStrategy(invalidPath);
        assertThrows(UncheckedIOException.class, () -> strategy.writeLog("Test message"));
    }

    @Test
    void writeLogShouldNotOverwriteExistingContent() throws IOException {
        Files.writeString(tempFile, "Existing content\n");
        FileLogStrategy strategy = new FileLogStrategy(tempFile.toString());
        strategy.writeLog("New message");
        String content = Files.readString(tempFile);
        assertTrue(content.contains("Existing content"));
        assertTrue(content.contains("New message"));
    }
}
