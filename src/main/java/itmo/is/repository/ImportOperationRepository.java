package itmo.is.repository;

import itmo.is.model.ImportOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ImportOperationRepository extends JpaRepository<ImportOperation, Long> {

    @EntityGraph(attributePaths = "person")
    List<ImportOperation> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "person")
    List<ImportOperation> findByPersonIdOrderByIdDesc(Long personId);
}
