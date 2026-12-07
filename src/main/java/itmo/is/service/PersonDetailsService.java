package itmo.is.service;

import itmo.is.model.PersonDetails;
import itmo.is.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
@RequiredArgsConstructor
public class PersonDetailsService implements UserDetailsService {
    private final PersonRepository personRepository;

    @Override
    public @NonNull PersonDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return personRepository.findByUsername(username)
                .map(p -> new PersonDetails(p.getId(), p.getUsername(), p.getPassword(), p.getRole()))
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
