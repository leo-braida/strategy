package com.logger;

public class LogManager {
    private LogStrategy strategy;

    public LogManager(LogStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(LogStrategy strategy) {
        this.strategy = strategy;
    }

    public LogStrategy getStrategy() {
        return strategy;
    }

    public void log(String msg) {
        if (strategy != null) {
            strategy.writeLog(msg);
        }
    }
}
