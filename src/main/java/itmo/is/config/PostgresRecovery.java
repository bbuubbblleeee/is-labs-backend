package itmo.is.config;

import com.arjuna.ats.jta.recovery.XAResourceRecoveryHelper;
import org.postgresql.xa.PGXADataSource;

import javax.sql.XAConnection;
import javax.transaction.xa.XAResource;
import java.sql.Connection;
import java.sql.SQLException;

final class PostgresRecovery implements XAResourceRecoveryHelper, AutoCloseable {
    private final PGXADataSource postgres;
    private XAConnection xaConnection;
    private Connection connection;

    PostgresRecovery(PGXADataSource postgres) {
        this.postgres = postgres;
    }

    @Override
    public boolean initialise(String parameters) {
        return true;
    }

    @Override
    public XAResource[] getXAResources() throws SQLException {
        if (connection == null || !connection.isValid(2)) {
            close();
            xaConnection = postgres.getXAConnection();
            connection = xaConnection.getConnection();
        }
        return new XAResource[]{xaConnection.getXAResource()};
    }

    @Override
    public void close() throws SQLException {
        if (xaConnection != null) {
            try {
                xaConnection.close();
            } finally {
                xaConnection = null;
                connection = null;
            }
        }
    }
}
