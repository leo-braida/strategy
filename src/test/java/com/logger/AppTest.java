package com.logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    private App app;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        app = new App();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void writeConsoleLogShouldPrintMessageToConsole() {
        String message = "Console log test";
        app.writeConsoleLog(message);
        String output = outContent.toString().trim();
        assertTrue(output.contains(message));
    }

    @Test
    void writeConsoleLogWithEmptyMessageShouldNotThrow() {
        assertDoesNotThrow(() -> app.writeConsoleLog(""));
    }

    @Test
    void writeConsoleLogWithNullMessageShouldNotThrow() {
        assertDoesNotThrow(() -> app.writeConsoleLog(null));
    }

    @Test
    void writeFileLogShouldCreateAndWriteToFile() throws IOException {
        Path tempFile = tempDir.resolve("app-test-log.txt");
        String message = "File log test";
        app.writeFileLog(tempFile.toString(), message);
        assertTrue(Files.exists(tempFile));
        String content = Files.readString(tempFile);
        assertTrue(content.contains(message));
    }

    @Test
    void writeFileLogShouldAppendToExistingFile() throws IOException {
        Path tempFile = tempDir.resolve("app-append-log.txt");
        Files.writeString(tempFile, "Pre-existing content\n");
        String message = "Appended message";
        app.writeFileLog(tempFile.toString(), message);
        String content = Files.readString(tempFile);
        assertTrue(content.contains("Pre-existing content"));
        assertTrue(content.contains(message));
    }

    @Test
    void writeFileLogWithEmptyMessageShouldNotThrow() throws IOException {
        Path tempFile = tempDir.resolve("app-empty-msg.txt");
        assertDoesNotThrow(() -> app.writeFileLog(tempFile.toString(), ""));
    }

    @Test
    void writeFileLogWithNullMessageShouldNotThrow() throws IOException {
        Path tempFile = tempDir.resolve("app-null-msg.txt");
        assertDoesNotThrow(() -> app.writeFileLog(tempFile.toString(), null));
    }

    @Test
    void writeFileLogWithNullFilePathShouldThrowException() {
        assertThrows(Exception.class, () -> app.writeFileLog(null, "Test message"));
    }

    @Test
    void writeFileLogToInvalidPathShouldThrowException() {
        String invalidPath = "/nonexistent/deeply/nested/dir/log.txt";
        assertThrows(Exception.class, () -> app.writeFileLog(invalidPath, "Test message"));
    }
}
