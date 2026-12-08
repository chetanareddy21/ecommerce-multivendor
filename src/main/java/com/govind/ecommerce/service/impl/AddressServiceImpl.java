package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.Address;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.AddressRepository;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public Address createAddress(Address address, User user) {

        Address savedAddress = addressRepository.save(address);

        user.getAddresses().add(savedAddress);
        userRepository.save(user);

        return savedAddress;
    }

    @Override
    public Set<Address> getUserAddresses(User user) {
        return user.getAddresses();
    }
}