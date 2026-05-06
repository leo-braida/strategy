package com.logger;

public class ConsoleLogStrategy implements LogStrategy {
    @Override
    public void writeLog(String msg) {
        System.out.println(msg);
    }
}
