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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggerIntegrationTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void appWriteConsoleLogShouldPrintMessageToSystemOut() {
        App app = new App();
        String message = "Integration console log message";
        app.writeConsoleLog(message);
        String output = outContent.toString().trim();
        assertTrue(output.contains(message));
    }

    @Test
    void appWriteFileLogShouldCreateFileWithCorrectContent() throws IOException {
        Path tempFile = tempDir.resolve("integration-log.txt");
        App app = new App();
        String message = "Integration file log message";
        app.writeFileLog(tempFile.toString(), message);
        assertTrue(Files.exists(tempFile));
        String content = Files.readString(tempFile);
        assertTrue(content.contains(message));
    }

    @Test
    void logManagerShouldDelegateMessageToConsoleStrategy() {
        outContent.reset();
        LogStrategy strategy = new ConsoleLogStrategy();
        LogManager logManager = new LogManager(strategy);
        String message = "Direct console delegation test";
        logManager.log(message);
        String output = outContent.toString().trim();
        assertTrue(output.contains(message));
    }

    @Test
    void logManagerShouldDelegateMessageToFileStrategy() throws IOException {
        Path tempFile = tempDir.resolve("direct-file-log.txt");
        LogStrategy strategy = new FileLogStrategy(tempFile.toString());
        LogManager logManager = new LogManager(strategy);
        String message = "Direct file delegation test";
        logManager.log(message);
        String content = Files.readString(tempFile);
        assertTrue(content.contains(message));
    }

    @Test
    void logManagerStrategySwitchShouldChangeLoggingDestination() throws IOException {
        outContent.reset();
        LogManager logManager = new LogManager(new ConsoleLogStrategy());
        String consoleMessage = "Console message";
        logManager.log(consoleMessage);
        String consoleOutput = outContent.toString().trim();
        assertTrue(consoleOutput.contains(consoleMessage));

        Path tempFile = tempDir.resolve("switch-log.txt");
        logManager.setStrategy(new FileLogStrategy(tempFile.toString()));
        String fileMessage = "File message";
        logManager.log(fileMessage);

        String fileContent = Files.readString(tempFile);
        assertTrue(fileContent.contains(fileMessage));
    }

    @Test
    void fullFlowMultipleMessagesToFileShouldPreserveOrder() throws IOException {
        Path tempFile = tempDir.resolve("order-log.txt");
        App app = new App();
        app.writeFileLog(tempFile.toString(), "First");
        app.writeFileLog(tempFile.toString(), "Second");
        app.writeFileLog(tempFile.toString(), "Third");
        String content = Files.readString(tempFile);
        int firstIndex = content.indexOf("First");
        int secondIndex = content.indexOf("Second");
        int thirdIndex = content.indexOf("Third");
        assertTrue(firstIndex < secondIndex && secondIndex < thirdIndex);
    }

    @Test
    void logManagerWithConsoleStrategyGetStrategyShouldReturnCorrectType() {
        LogStrategy strategy = new ConsoleLogStrategy();
        LogManager logManager = new LogManager(strategy);
        assertEquals(ConsoleLogStrategy.class, logManager.getStrategy().getClass());
    }

    @Test
    void logManagerWithFileStrategyGetStrategyShouldReturnCorrectType() throws IOException {
        Path tempFile = tempDir.resolve("type-check-log.txt");
        LogStrategy strategy = new FileLogStrategy(tempFile.toString());
        LogManager logManager = new LogManager(strategy);
        assertEquals(FileLogStrategy.class, logManager.getStrategy().getClass());
    }
}
