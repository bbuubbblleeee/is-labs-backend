package itmo.is.config;

import jakarta.transaction.TransactionManager;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.validation.ValidatorFactory;
import org.apache.tomcat.dbcp.dbcp2.managed.BasicManagedDataSource;
import org.postgresql.xa.PGXADataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.IsolationLevelDataSourceAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Duration;
import java.util.Map;

@Configuration
@EnableTransactionManagement(order = 0)
@EnableJpaRepositories(basePackages = "itmo.is.repository")
@PropertySource(value = "${app.config:classpath:db.properties}", ignoreResourceNotFound = true)
public class PersistenceConfig {
    @Bean
    public PGXADataSource postgres(@Value("${db.url}") String url,
                                  @Value("${db.username}") String username,
                                  @Value("${db.password}") String password,
                                  @Value("${import.demo.pause-before-postgres-commit-ms:0}") long pauseBeforeCommitMs) {
        PGXADataSource postgres = new PostgresXaDataSource(pauseBeforeCommitMs);
        postgres.setUrl(url);
        postgres.setUser(username);
        postgres.setPassword(password);
        postgres.setConnectTimeout(3);
        postgres.setSocketTimeout(10);
        return postgres;
    }

    @Bean(destroyMethod = "close")
    public BasicManagedDataSource connectionPool(PGXADataSource postgres,
                                                 TransactionManager transactionManager,
                                                 TransactionSynchronizationRegistry registry) {
        BasicManagedDataSource pool = new BasicManagedDataSource();
        pool.setXaDataSourceInstance(postgres);
        pool.setTransactionManager(transactionManager);
        pool.setTransactionSynchronizationRegistry(registry);
        pool.setMaxTotal(10);
        pool.setMinIdle(2);
        pool.setMaxWait(Duration.ofSeconds(10));
        pool.setDurationBetweenEvictionRuns(Duration.ofSeconds(30));
        pool.setDefaultTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        return pool;
    }

    @Bean
    public DataSource dataSource(BasicManagedDataSource connectionPool) {
        IsolationLevelDataSourceAdapter adapter = new IsolationLevelDataSourceAdapter() {
            @Override
            protected Boolean getCurrentReadOnlyFlag() {
                // DBCP2 запрещает setReadOnly после присоединения соединения к XA.
                return null;
            }
        };
        adapter.setTargetDataSource(connectionPool);
        return adapter;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            @Qualifier("dataSource") DataSource dataSource, ValidatorFactory validatorFactory,
            @Value("${db.schema-action:validate}") String schemaAction) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setJtaDataSource(dataSource);
        emf.setPackagesToScan("itmo.is.model");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        emf.setJpaPropertyMap(Map.ofEntries(
                Map.entry("hibernate.hbm2ddl.auto", schemaAction),
                Map.entry("hibernate.hbm2ddl.halt_on_error", true),
                Map.entry("hibernate.transaction.jta.platform",
                        "org.hibernate.engine.transaction.jta.platform.internal.NarayanaJtaPlatform"),
                Map.entry("hibernate.connection.handling_mode", "DELAYED_ACQUISITION_AND_RELEASE_AFTER_TRANSACTION"),
                Map.entry("hibernate.cache.use_second_level_cache", true),
                Map.entry("hibernate.cache.region.factory_class", "jcache"),
                Map.entry("hibernate.javax.cache.provider", "org.ehcache.jsr107.EhcacheCachingProvider"),
                Map.entry("hibernate.javax.cache.uri", "ehcache.xml"),
                Map.entry("hibernate.javax.cache.missing_cache_strategy", "fail"),
                Map.entry("jakarta.persistence.validation.mode", "CALLBACK"),
                Map.entry("jakarta.persistence.validation.factory", validatorFactory)));
        return emf;
    }
}
