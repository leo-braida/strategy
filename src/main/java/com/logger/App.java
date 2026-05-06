package com.logger;

public class App {
    public void writeConsoleLog(String msg) {
        LogStrategy strategy = new ConsoleLogStrategy();
        LogManager logManager = new LogManager(strategy);
        logManager.log(msg);
    }

    public void writeFileLog(String filePath, String msg) {
        LogStrategy strategy = new FileLogStrategy(filePath);
        LogManager logManager = new LogManager(strategy);
        logManager.log(msg);
    }
}
