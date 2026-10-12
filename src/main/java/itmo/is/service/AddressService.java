package itmo.is.service;

import itmo.is.dao.AddressDao;
import itmo.is.dao.CoordinatesDao;
import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.mapper.AddressMapper;
import itmo.is.mapper.CoordinatesMapper;
import itmo.is.model.Address;
import itmo.is.model.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {
    private final AddressDao addressDao;
    private final AddressMapper addressMapper;

    public AddressResponse save(AddressRequest request) {
        Address address = addressMapper.toEntity(request);
        addressDao.save(address);
        return addressMapper.toResponse(address);
    }

}