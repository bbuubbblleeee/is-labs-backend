package itmo.is.service;

import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.dto.response.OrganizationResponse;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Coordinates;
import itmo.is.model.Organization;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CoordinatesService {
    private final CoordinatesDao coordinatesDao;
    private final CoordinatesMapper coordinatesMapper;

    public CoordinatesResponse save(CoordinatesRequest request) {
        Coordinates coordinates = coordinatesMapper.toEntity(request);
        coordinatesDao.save(coordinates);
        return coordinatesMapper.toResponse(coordinates);
    }

}
