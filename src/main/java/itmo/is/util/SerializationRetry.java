package itmo.is.util;

import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

// PostgreSQL обрывает транзакцию REPEATABLE READ / SERIALIZABLE с кодом 40001, если она конфликтует
// с параллельной. Такую транзакцию нужно просто выполнить заново - уже на свежих данных.
// Вызывать только снаружи транзакции (из контроллера): каждая попытка - новая транзакция
public final class SerializationRetry {
    private static final int MAX_ATTEMPTS = 10;

    private SerializationRetry() {
    }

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

    public static void run(Runnable action) {
        run(() -> {
            action.run();
            return null;
        });
    }

    private static boolean isSerializationFailure(Throwable exception) {
        for (Throwable cause = exception; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException && "40001".equals(sqlException.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    // Случайная пауза, чтобы конфликтующие запросы не повторились снова одновременно
    private static void pause(int attempt) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(10, 50L * attempt));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
