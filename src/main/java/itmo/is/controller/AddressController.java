package itmo.is.controller;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.dto.response.CoordinatesWithUsageResponse;
import itmo.is.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    public List<AddressWithUsageResponse> findAll(){
        return addressService.findAll();
    }


    @PostMapping
    public AddressResponse createAddress(@RequestBody @Valid AddressRequest addressRequest) {
        return addressService.save(addressRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteAddress(@PathVariable Long id,
                              @Nullable @RequestParam("replacementId") Long replacementId) {
        addressService.removeById(id, replacementId);
    }
}
