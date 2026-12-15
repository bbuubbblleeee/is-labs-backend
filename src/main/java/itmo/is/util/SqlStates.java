package itmo.is.util;

import java.sql.SQLException;

public final class SqlStates {
    public static final String SERIALIZATION_FAILURE = "40001";
    public static final String INTEGRITY_VIOLATION_CLASS = "23";

    private SqlStates() {}

    public static boolean contains(Throwable exception, String prefix) {
        for (Throwable cause = exception; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException && sqlException.getSQLState() != null
                    && sqlException.getSQLState().startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
