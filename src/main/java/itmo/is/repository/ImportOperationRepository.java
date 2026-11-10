package itmo.is.repository;

import itmo.is.model.ImportOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ImportOperationRepository extends JpaRepository<ImportOperation, Long> {

    // JOIN FETCH: пользователь нужен для каждой строки истории, грузим его тем же запросом
    @Query("SELECT i FROM ImportOperation i JOIN FETCH i.person ORDER BY i.id DESC")
    List<ImportOperation> findAllWithPerson();

    @Query("SELECT i FROM ImportOperation i JOIN FETCH i.person p WHERE p.id = :personId ORDER BY i.id DESC")
    List<ImportOperation> findAllByPersonId(Long personId);
}
