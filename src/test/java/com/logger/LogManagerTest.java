package com.logger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LogManagerTest {

    @Mock
    private LogStrategy mockStrategy;

    @Mock
    private LogStrategy anotherMockStrategy;

    private LogManager logManager;

    @BeforeEach
    void setUp() {
        logManager = new LogManager(mockStrategy);
    }

    @Test
    void constructorShouldAcceptValidStrategy() {
        LogManager manager = new LogManager(mockStrategy);
        assert manager.getStrategy() == mockStrategy;
    }

    @Test
    void constructorShouldAcceptNullStrategy() {
        LogManager manager = new LogManager(null);
        assertNull(manager.getStrategy());
    }

    @Test
    void getStrategyShouldReturnAssignedStrategy() {
        assertEquals(mockStrategy, logManager.getStrategy());
    }

    @Test
    void setStrategyShouldUpdateToNewStrategy() {
        logManager.setStrategy(anotherMockStrategy);
        assertEquals(anotherMockStrategy, logManager.getStrategy());
    }

    @Test
    void setStrategyShouldAcceptNull() {
        logManager.setStrategy(null);
        assertNull(logManager.getStrategy());
    }

    @Test
    void logShouldDelegateToStrategyWriteLog() {
        String message = "Test message";
        logManager.log(message);
        verify(mockStrategy, times(1)).writeLog(message);
    }

    @Test
    void logShouldDelegateExactMessageToStrategy() {
        String message = "Another test message";
        logManager.log(message);
        verify(mockStrategy).writeLog(message);
    }

    @Test
    void logWithNullMessageShouldDelegateToStrategy() {
        logManager.log(null);
        verify(mockStrategy).writeLog(null);
    }

    @Test
    void logWithNullStrategyShouldNotThrow() {
        LogManager manager = new LogManager(null);
        assertDoesNotThrow(() -> manager.log("Test message"));
    }

    @Test
    void multipleSetStrategyCallsShouldUpdateStrategyEachTime() {
        logManager.setStrategy(anotherMockStrategy);
        logManager.log("First strategy call");
        verify(anotherMockStrategy).writeLog("First strategy call");

        logManager.setStrategy(mockStrategy);
        logManager.log("Second strategy call");
        verify(mockStrategy).writeLog("Second strategy call");
    }
}
