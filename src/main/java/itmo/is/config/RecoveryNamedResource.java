package itmo.is.config;

import org.jboss.tm.XAResourceWrapper;

import javax.transaction.xa.XAResource;

public interface RecoveryNamedResource extends XAResourceWrapper {
    @Override
    default String getProductName() {
        return getJndiName();
    }

    @Override
    default String getProductVersion() {
        return null;
    }

    @Override
    default XAResource getResource() {
        return this;
    }
}
