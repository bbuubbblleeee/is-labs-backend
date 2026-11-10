package itmo.is.util;

import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public final class SerializationRetry {
    private static final int MAX_ATTEMPTS = 10;
    // постгрес обрывает транзакцию repeatable read/serializable с кодом 40001, если она конфликтует с параллельной
    private static final String SERIALIZATION_FAILURE_CODE = "40001";

    private SerializationRetry() {}

    public static <T> T run(Supplier<T> action) {
        for (int attempt = 1; ; attempt++) {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (attempt == MAX_ATTEMPTS || !isSerializationFailure(e)) {
                    throw e;
                }
                pause(attempt);
            }
        }
    }

//    public static void run(Runnable action) {
//        run(() -> {
//            action.run();
//            return null;
//        });
//    }

    private static boolean isSerializationFailure(Throwable exception) {
        for (Throwable cause = exception; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && SERIALIZATION_FAILURE_CODE.equals(sqlException.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    private static void pause(int attempt) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(10, Math.min(1000L, 25L << attempt)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
