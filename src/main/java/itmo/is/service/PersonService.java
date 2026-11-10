package itmo.is.service;

import itmo.is.dto.request.RegistrationRequest;
import itmo.is.exception.BadRequestException;
import itmo.is.model.Person;
import itmo.is.model.Role;
import itmo.is.repository.PersonRepository;
import itmo.is.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class PersonService {
    private final PersonRepository personRepository;
    private final Messages messages;
    private final PasswordEncoder passwordEncoder;

    public Person save(RegistrationRequest request) {
        validatePasswords(request);
        String username = request.username().trim();
        if (personRepository.existsByUsername(username)){
            throw new BadRequestException(messages.getMessage("error.username_already_exists"), "username");
        }
        Person person = Person.builder()
                .username(username)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();
        return personRepository.save(person);
    }

    private void validatePasswords(RegistrationRequest request) {
        if (!request.password().equals(request.repeatPassword())) {
            throw new BadRequestException(messages.getMessage("validation.repeat_password.invalid"), "repeatPassword");
        }
    }

}
