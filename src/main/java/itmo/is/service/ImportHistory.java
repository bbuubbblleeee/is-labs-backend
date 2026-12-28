package itmo.is.service;

import itmo.is.model.ImportOperation;
import itmo.is.model.ImportStatus;
import itmo.is.model.PersonDetails;
import itmo.is.repository.ImportOperationRepository;
import itmo.is.repository.PersonRepository;
import itmo.is.websocket.UpdatesNotifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.HashSet;
import java.util.Set;

@Component
class ImportHistory {
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;
    private final ImportOperationRepository operations;
    private final PersonRepository people;
    private final UpdatesNotifier updates;
    private final Set<Long> active = new HashSet<>();
    private final Set<Long> recovering = new HashSet<>();

    ImportHistory(@Qualifier("dataSource") DataSource dataSource, PlatformTransactionManager manager,
                  ImportOperationRepository operations, PersonRepository people, UpdatesNotifier updates) {
        jdbc = new JdbcTemplate(dataSource);
        transaction = new TransactionTemplate(manager);
        this.operations = operations;
        this.people = people;
        this.updates = updates;
    }

    long begin(PersonDetails user, String fileName) {
        synchronized (active) {
            long id = transaction.execute(status -> operations.save(ImportOperation.builder()
                    .status(ImportStatus.PENDING)
                    .person(people.getReferenceById(user.getId()))
                    .fileName(fileName == null || fileName.isBlank() ? "import.json"
                            : fileName.substring(0, Math.min(255, fileName.length())))
                    .build()).getId());
            active.add(id);
            return id;
        }
    }

    ImportStatus status(long id) {
        return ImportStatus.valueOf(jdbc.queryForObject("SELECT status FROM importoperation WHERE id = ?", String.class, id));
    }

    void finishFailed(long id, RuntimeException originalError) {
        try {
            if (failIfUnlocked(id)) {
                updates.refreshAll();
                return;
            }
        } catch (RuntimeException historyError) {
            originalError.addSuppressed(historyError);
        }
        synchronized (active) {
            // пишем в recovering, чтобы потом по вебсокету отправить рефреш
            recovering.add(id);
        }
    }

    void release(long id) {
        synchronized (active) {
            active.remove(id);
        }
    }

    @Scheduled(fixedDelay = 5000)
    void reconcile() {
        var pending = jdbc.queryForList("SELECT id FROM importoperation WHERE status = 'PENDING'", Long.class);
        Set<Long> candidates;
        synchronized (active) {
            recovering.addAll(pending);
            candidates = new HashSet<>(recovering);
            candidates.removeAll(active);
        }

        boolean shouldRefresh = false;
        for (long id : candidates) {
            failIfUnlocked(id);
            if (status(id) != ImportStatus.PENDING) {
                synchronized (active) {
                    recovering.remove(id);
                }
                shouldRefresh = true;
            }
        }
        if (shouldRefresh) {
            updates.refreshAll();
        }
    }

    private boolean failIfUnlocked(long id) {
        // подготовленная ветка постгреса держит блокировку до завершения 2пк, скипаем эти строки
        return jdbc.update("""
                UPDATE importoperation SET status = 'FAILED'
                WHERE id IN (SELECT id FROM importoperation WHERE id = ? AND status = 'PENDING'
                             FOR UPDATE SKIP LOCKED)
                """, id) != 0;
    }
}
