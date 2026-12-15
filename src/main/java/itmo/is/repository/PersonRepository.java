package itmo.is.repository;

import itmo.is.model.Person;
import itmo.is.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {
    Optional<Person> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByRole(Role role);
}
