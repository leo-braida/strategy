package com.logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleLogStrategyTest {

    private ConsoleLogStrategy consoleLogStrategy;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        consoleLogStrategy = new ConsoleLogStrategy();
        System.setOut(new PrintStream(outContent));
    }
    
    @Test
    void writeLogWithValidMessageShouldPrintToConsole() {
        String message = "Test log message";
        consoleLogStrategy.writeLog(message);
        String output = outContent.toString().trim();
        assertTrue(output.contains(message));
    }
}
