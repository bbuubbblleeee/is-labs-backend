package itmo.is.controller;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.request.CoordinatesRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.CoordinatesResponse;
import itmo.is.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @PostMapping
    public AddressResponse createAddress(@RequestBody @Valid AddressRequest addressRequest) {
        return addressService.save(addressRequest);
    }
}
