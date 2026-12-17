package util;

import java.util.concurrent.ThreadLocalRandom;

public final class ThreadManager {
    private ThreadManager() {
    }

    public static Thread startWorker(String name, Runnable runnable) {
        Thread thread = new Thread(runnable, name);
        thread.start();
        return thread;
    }

    public static void sleepRandom(int minMillis, int maxMillis) {
        int delay = ThreadLocalRandom.current().nextInt(minMillis, maxMillis + 1);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
