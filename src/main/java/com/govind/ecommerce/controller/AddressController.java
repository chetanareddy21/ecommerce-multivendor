package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Address;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.AddressRepository;
import com.govind.ecommerce.service.AddressService;
import com.govind.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserService userService;
    private final AddressRepository addressRepository;

    @PostMapping
    public ResponseEntity<Address> createAddress(
            @RequestBody Address address,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        Address savedAddress = addressService.createAddress(address, user);

        return new ResponseEntity<>(savedAddress, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Set<Address>> getUserAddresses(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        Set<Address> addresses = addressService.getUserAddresses(user);

        return new ResponseEntity<>(addresses, HttpStatus.OK);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long addressId,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new Exception("Address not found"));

        if (!user.getAddresses().contains(address)) {
            throw new Exception("You don't have access to this address");
        }

        user.getAddresses().remove(address);
        addressRepository.delete(address);

        return ResponseEntity.noContent().build();
    }
}