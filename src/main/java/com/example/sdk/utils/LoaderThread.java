package com.example.sdk.utils;

public class LoaderThread implements Runnable {
    private final String message;
    private volatile boolean running = true;

    public LoaderThread(String message) {
        this.message = message;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        String[] symbols = {"|", "/", "-", "\\"};
        int i = 0;
        while (running) {
            System.out.print("\r" + ConsoleColors.BRIGHT_YELLOW + message + " " + symbols[i++ % symbols.length]);
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.print("\r");
    }
}
