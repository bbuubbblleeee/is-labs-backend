package itmo.is.service;

import itmo.is.model.Person;
import itmo.is.model.Role;
import itmo.is.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminInitializer {
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${admin.username}")
    private String username;
    @Value("${admin.password}")
    private String password;

    @Transactional
    @EventListener(value = ContextRefreshedEvent.class, condition = "#root.event.applicationContext.parent == null")
    public void initialize() {
        if (!personRepository.existsByRole(Role.ADMIN)) {
            personRepository.save(Person.builder().username(username)
                    .password(passwordEncoder.encode(password)).role(Role.ADMIN).build());
        }
    }
}
