package itmo.is.controller;

import itmo.is.dto.request.LoginRequest;
import itmo.is.dto.request.RegistrationRequest;
import itmo.is.dto.response.PersonResponse;
import itmo.is.model.Person;
import itmo.is.model.PersonDetails;
import itmo.is.repository.PersonRepository;
import itmo.is.service.PersonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jdk.jfr.Registered;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class PersonController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final PersonService personService;

    @PostMapping("/login")
    public PersonResponse login(@RequestBody @Valid LoginRequest request, HttpServletRequest httpRequest,
                        HttpServletResponse httpResponse) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        // Защита от фиксации сессии: после входа id сессии должен быть новым
        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);
        if (!(auth.getPrincipal() instanceof PersonDetails details)) {
            throw new IllegalStateException("Unexpected principal type");
        }
        return new PersonResponse(details.getId(), details.getUsername(), details.getRole().name());
    }

    @PostMapping("/register")
    public PersonResponse register(@RequestBody @Valid RegistrationRequest request, HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse) {
        personService.save(request);
        return login(new LoginRequest(request.username(), request.password()), httpRequest, httpResponse);
    }

    @GetMapping("/me")
    public PersonResponse me(@AuthenticationPrincipal PersonDetails details) {
        return new PersonResponse(details.getId(), details.getUsername(), details.getRole().name());
    }
}
