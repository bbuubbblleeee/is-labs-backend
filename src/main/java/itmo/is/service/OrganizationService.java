package itmo.is.service;

import itmo.is.dao.OrganizationDao;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationDao organizationDao;


}
