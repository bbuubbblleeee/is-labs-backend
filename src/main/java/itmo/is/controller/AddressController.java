package itmo.is.controller;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.response.AddressResponse;
import itmo.is.dto.response.AddressWithUsageResponse;
import itmo.is.service.AddressService;
import itmo.is.util.SerializationRetry;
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
                              @RequestParam(value = "replacementId", required = false) @Nullable Long replacementId) {
        SerializationRetry.run(() -> addressService.removeById(id, replacementId));
    }
}
