package com.fashionstore.address;

import com.fashionstore.user.User;
import com.fashionstore.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AddressResponse> list(String userEmail) {
        userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return addressRepository.findByUserEmailOrderByDefaultAddressDescIdDesc(userEmail)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AddressResponse add(String userEmail, AddressRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (Boolean.TRUE.equals(request.getDefaultAddress())) {
            clearDefaults(userEmail);
        }

        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setLine1(request.getLine1());
        address.setLine2(request.getLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setDefaultAddress(Boolean.TRUE.equals(request.getDefaultAddress()));
        addressRepository.save(address);

        return toResponse(address);
    }

    @Transactional
    public AddressResponse setDefault(String userEmail, Long addressId) {
        Address address = addressRepository.findByIdAndUserEmail(addressId, userEmail)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        clearDefaults(userEmail);
        address.setDefaultAddress(true);
        addressRepository.save(address);
        return toResponse(address);
    }

    @Transactional
    public void remove(String userEmail, Long addressId) {
        Address address = addressRepository.findByIdAndUserEmail(addressId, userEmail)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        addressRepository.delete(address);
    }

    private void clearDefaults(String userEmail) {
        addressRepository.findByUserEmailOrderByDefaultAddressDescIdDesc(userEmail)
                .forEach(address -> address.setDefaultAddress(false));
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getLine1(),
                address.getLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.isDefaultAddress()
        );
    }
}
