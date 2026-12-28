package itmo.is.util;

import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class SqlStates {
    public static final String SERIALIZATION_FAILURE = "40001";
    public static final String INTEGRITY_VIOLATION_CLASS = "23"; // нарушения ограничений целостности

    private SqlStates() {}

    public static boolean contains(Throwable exception, String prefix) {
        return contains(exception, prefix, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    private static boolean contains(Throwable error, String prefix, Set<Throwable> visited) {
        if (error == null || !visited.add(error)) {
            return false;
        }
        if (error instanceof SQLException sql
                && ((sql.getSQLState() != null && sql.getSQLState().startsWith(prefix))
                    || contains(sql.getNextException(), prefix, visited))) {
            return true;
        }
        if (contains(error.getCause(), prefix, visited)) {
            return true;
        }
        // narayana прикрепляет ошибки xa prepare и commit как suppressed
        for (Throwable suppressed : error.getSuppressed()) {
            if (contains(suppressed, prefix, visited)) {
                return true;
            }
        }
        return false;
    }
}
