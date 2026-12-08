package com.govind.ecommerce.service;

import com.govind.ecommerce.model.Address;
import com.govind.ecommerce.model.User;

import java.util.Set;

public interface AddressService {

    Address createAddress(Address address, User user);

    Set<Address> getUserAddresses(User user);
}