package itmo.is.config;

import jakarta.persistence.EntityManagerFactory;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.hibernate.SessionEventListener;
import org.springframework.core.annotation.Order;
import org.springframework.orm.jpa.EntityManagerFactoryUtils;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
@RequiredArgsConstructor
@Order(1)
public class CacheLogging {
    private static final Logger LOG = Logger.getLogger(CacheLogging.class.getName());

    private final EntityManagerFactory entityManagerFactory;
    @Getter
    @Setter
    private volatile boolean enabled;

    @Around("execution(* itmo.is.service.OrganizationService.findById(..)) && args(id)")
    public Object logCacheReads(ProceedingJoinPoint call, Long id) throws Throwable {
        if (!enabled) {
            return call.proceed();
        }
        var entityManager = EntityManagerFactoryUtils.getTransactionalEntityManager(entityManagerFactory);
        if (entityManager == null) {
            return call.proceed();
        }
        CacheReads reads = new CacheReads();
        entityManager.unwrap(Session.class).addEventListeners(reads);
        try {
            return call.proceed();
        } finally {
            LOG.info("L2 Organization id=" + id + " hits=" + reads.hits + " misses=" + reads.misses);
        }
    }

    private static class CacheReads implements SessionEventListener {
        private int hits;
        private int misses;

        @Override
        public void cacheGetEnd(boolean hit) {
            if (hit) {
                hits++;
            } else {
                misses++;
            }
        }
    }
}
