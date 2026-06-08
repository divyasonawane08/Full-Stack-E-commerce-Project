package com.ecommerce.backend.address.service;

import com.ecommerce.backend.address.entity.Address;
import com.ecommerce.backend.address.repository.AddressRepository;
import com.ecommerce.backend.auth.entity.User;
import com.ecommerce.backend.auth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    public List<Address> findForUser(String username) {
        return addressRepository.findAllByUser_UsernameOrderByCreatedAtDesc(username);
    }

    public Address saveForUser(String username, Address address) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("user_not_found"));
        address.setUser(user);
        return addressRepository.save(address);
    }

    public Address updateForUser(String username, Long addressId, Address updatedAddress) {
        Address existing = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("address_not_found"));
        if (!existing.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("address_forbidden");
        }
        existing.setBuildingName(updatedAddress.getBuildingName());
        existing.setStreet(updatedAddress.getStreet());
        existing.setCity(updatedAddress.getCity());
        existing.setState(updatedAddress.getState());
        existing.setPincode(updatedAddress.getPincode());
        existing.setCountry(updatedAddress.getCountry());
        return addressRepository.save(existing);
    }

    public void deleteForUser(String username, Long addressId) {
        Address existing = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("address_not_found"));
        if (!existing.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("address_forbidden");
        }
        addressRepository.delete(existing);
    }
}