package itmo.is.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/organizations")
public class OrganizationController {

    @GetMapping
    public String getOrganizations() {
        return "Organizations";
    }
}
