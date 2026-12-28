package itmo.is.config;

import com.arjuna.ats.arjuna.common.CoreEnvironmentBeanException;
import com.arjuna.ats.arjuna.common.arjPropertyManager;
import com.arjuna.ats.arjuna.common.recoveryPropertyManager;
import com.arjuna.ats.arjuna.recovery.RecoveryManager;
import com.arjuna.ats.arjuna.coordinator.TransactionReaper;
import com.arjuna.ats.internal.arjuna.recovery.AtomicActionRecoveryModule;
import com.arjuna.ats.internal.jta.recovery.arjunacore.JTAActionStatusServiceXAResourceOrphanFilter;
import com.arjuna.ats.internal.jta.recovery.arjunacore.JTANodeNameXAResourceOrphanFilter;
import com.arjuna.ats.internal.jta.recovery.arjunacore.JTATransactionLogXAResourceOrphanFilter;
import com.arjuna.ats.internal.jta.recovery.arjunacore.XARecoveryModule;
import com.arjuna.ats.internal.jta.resources.arjunacore.XAResourceRecord;
import com.arjuna.ats.internal.jta.resources.arjunacore.XAResourceRecordWrappingPlugin;
import com.arjuna.ats.internal.jta.transaction.arjunacore.TransactionSynchronizationRegistryImple;
import com.arjuna.ats.jta.recovery.XAResourceRecoveryHelper;
import com.arjuna.ats.jta.common.jtaPropertyManager;
import itmo.is.storage.ImportFileParticipant;
import jakarta.transaction.TransactionManager;
import jakarta.transaction.TransactionSynchronizationRegistry;
import org.postgresql.xa.PGXADataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.jta.JtaTransactionManager;

import javax.transaction.xa.XAResource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Configuration
@EnableScheduling
public class JtaConfig {
    @Bean
    public TransactionManager narayana(@Value("${import.jta.directory:${catalina.base}/lab3-jta}") String directory,
                                       @Value("${import.jta.node:lab3}") String node) throws IOException, CoreEnvironmentBeanException {
        String journal = Files.createDirectories(Path.of(directory).toAbsolutePath().resolve("transactions")).toString();
        arjPropertyManager.getObjectStoreEnvironmentBean().setObjectStoreDir(journal);
        arjPropertyManager.getCoreEnvironmentBean().setNodeIdentifier(node);
        arjPropertyManager.getCoordinatorEnvironmentBean().setTransactionStatusManagerEnable(false);
        var jta = jtaPropertyManager.getJTAEnvironmentBean();
        jta.setXaRecoveryNodes(List.of(node));
        jta.setXAResourceRecordWrappingPlugin(new XAResourceRecordWrappingPlugin() {
            @Override
            public void transcribeWrapperData(XAResourceRecord record) {
                if (record.value() instanceof RecoveryNamedResource resource) {
                    record.setJndiName(resource.getJndiName());
                }
            }

            @Override
            public Integer getEISName(XAResource resource) {
                if (resource instanceof RecoveryNamedResource named) {
                    return named.getJndiName().equals("lab3/PostgreSQL") ? 1 : 2;
                }
                return 0;
            }

            @Override
            public String getEISName(Integer id) {
                return switch (id) {
                    case 1 -> "lab3/PostgreSQL";
                    case 2 -> "lab3/S3";
                    default -> null;
                };
            }
        });
        jta.setXaResourceOrphanFilters(List.of(new JTATransactionLogXAResourceOrphanFilter(),
                new JTAActionStatusServiceXAResourceOrphanFilter(), new JTANodeNameXAResourceOrphanFilter()));
        return com.arjuna.ats.jta.TransactionManager.transactionManager();
    }

    @Bean
    public TransactionSynchronizationRegistry synchronizationRegistry(TransactionManager narayana) {
        return new TransactionSynchronizationRegistryImple();
    }

    @Bean
    public JtaTransactionManager transactionManager(TransactionManager narayana,
                                                    TransactionSynchronizationRegistry registry) {
        JtaTransactionManager manager = new JtaTransactionManager(
                //todo: импортировать или убрать com.arjuna.ats.jta.UserTransaction.userTransaction()
                com.arjuna.ats.jta.UserTransaction.userTransaction(), narayana);
        manager.setTransactionSynchronizationRegistry(registry);
        manager.setAllowCustomIsolationLevels(true);
        return manager;
    }

    @Bean(destroyMethod = "close")
    public AutoCloseable recoveryManager(ImportFileParticipant files, PostgresRecovery postgres) {
        var recovery = recoveryPropertyManager.getRecoveryEnvironmentBean();
        recovery.setPeriodicRecoveryPeriod(10);
        recovery.setRecoveryBackoffPeriod(2);
        recovery.setRecoveryListener(false);
        recovery.setRecoveryModules(List.of(new AtomicActionRecoveryModule(), xaRecovery(files, postgres)));
        RecoveryManager manager = RecoveryManager.manager(RecoveryManager.INDIRECT_MANAGEMENT);
        return () -> {
            manager.terminate();
            TransactionReaper.terminate(false); // контроль таймаутов
        };
    }

    private XARecoveryModule xaRecovery(ImportFileParticipant files, PostgresRecovery postgres) {
        XARecoveryModule module = new XARecoveryModule();
        module.addXAResourceRecoveryHelper(postgres);
        module.addXAResourceRecoveryHelper(new XAResourceRecoveryHelper() {
            @Override
            public boolean initialise(String parameters) {
                return true;
            }

            @Override
            public XAResource[] getXAResources() {
                return new XAResource[]{files.recoveryResource()};
            }
        });
        return module;
    }

    @Bean(destroyMethod = "close")
    public PostgresRecovery postgresRecovery(PGXADataSource postgres) {
        return new PostgresRecovery(postgres);
    }
}
