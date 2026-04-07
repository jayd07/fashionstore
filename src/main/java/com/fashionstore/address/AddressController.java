package com.fashionstore.address;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public List<AddressResponse> list(Authentication authentication) {
      return addressService.list(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<AddressResponse> add(
            Authentication authentication,
            @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(addressService.add(authentication.getName(), request));
    }

    @PutMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefault(
            Authentication authentication,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(addressService.setDefault(authentication.getName(), addressId));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> remove(Authentication authentication, @PathVariable Long addressId) {
        addressService.remove(authentication.getName(), addressId);
        return ResponseEntity.noContent().build();
    }
}
