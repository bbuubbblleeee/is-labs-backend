package itmo.is.util;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public final class SerializationRetry {
    private static final int MAX_ATTEMPTS = 16;

    private SerializationRetry() {}

    public static <T> T run(Supplier<T> action) {
        for (int attempt = 1; ; attempt++) {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (attempt == MAX_ATTEMPTS || !SqlStates.contains(e, SqlStates.SERIALIZATION_FAILURE)) {
                    throw e;
                }
                pause(attempt);
            }
        }
    }

    public static void run(Runnable action) {
        run(() -> {
            action.run();
            return null;
        });
    }

    private static void pause(int attempt) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(10, Math.min(1000L, 25L << attempt)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
