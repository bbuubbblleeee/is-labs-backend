package itmo.is.config;

import itmo.is.util.SqlStates;
import org.postgresql.core.BaseConnection;
import org.postgresql.xa.PGXAConnection;
import org.postgresql.xa.PGXADataSource;

import javax.sql.XAConnection;
import javax.transaction.xa.XAException;
import javax.transaction.xa.Xid;
import java.sql.SQLException;
import java.util.logging.Logger;

final class PostgresXaDataSource extends PGXADataSource {
    private static final Logger LOG = Logger.getLogger(PostgresXaDataSource.class.getName());
    private final long pauseBeforeCommitMs;

    PostgresXaDataSource(long pauseBeforeCommitMs) {
        this.pauseBeforeCommitMs = pauseBeforeCommitMs;
    }

    @Override
    public XAConnection getXAConnection(String user, String password) throws SQLException {
        return new PostgresConnection(getConnection(user, password).unwrap(BaseConnection.class), pauseBeforeCommitMs);
    }

    private static class PostgresConnection extends PGXAConnection implements RecoveryNamedResource {
        private final long pauseBeforeCommitMs;

        PostgresConnection(BaseConnection connection, long pauseBeforeCommitMs) throws SQLException {
            super(connection);
            this.pauseBeforeCommitMs = pauseBeforeCommitMs;
        }

        @Override
        public String getJndiName() {
            return "lab3/PostgreSQL";
        }

        @Override
        public int prepare(Xid xid) throws XAException {
            try {
                return super.prepare(xid);
            } catch (XAException e) {
                throw mapSerializationFailure(e);
            }
        }

        @Override
        public void commit(Xid xid, boolean onePhase) throws XAException {
            if (!onePhase && pauseBeforeCommitMs > 0) {
                LOG.info("Решение COMMIT записано, пауза перед COMMIT PREPARED");
                try {
                    Thread.sleep(pauseBeforeCommitMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    XAException error = new XAException(XAException.XAER_RMFAIL);
                    error.initCause(e);
                    throw error;
                }
            }
            try {
                super.commit(xid, onePhase);
            } catch (XAException e) {
                throw onePhase ? mapSerializationFailure(e) : e;
            }
        }

        private XAException mapSerializationFailure(XAException e) {
            // при подготовке или однофазной фиксации 40001 упаковывается в XAException с кодом XAER_RMFAIL
            if (SqlStates.contains(e, SqlStates.SERIALIZATION_FAILURE)) {
                e.errorCode = XAException.XA_RBTRANSIENT;
            }
            return e;
        }
    }
}
