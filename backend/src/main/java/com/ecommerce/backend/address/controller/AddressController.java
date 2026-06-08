package com.ecommerce.backend.address.controller;

import com.ecommerce.backend.address.dto.AddressRequest;
import com.ecommerce.backend.address.entity.Address;
import com.ecommerce.backend.address.service.AddressService;
import com.ecommerce.backend.auth.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public List<Address> list(Authentication authentication) {
        return addressService.findForUser(currentUsername(authentication));
    }

    @PostMapping
    public Address create(Authentication authentication, @RequestBody AddressRequest request) {
        Address address = toAddress(request);
        return addressService.saveForUser(currentUsername(authentication), address);
    }

    @PutMapping("/{addressId}")
    public Address update(Authentication authentication, @PathVariable Long addressId, @RequestBody AddressRequest request) {
        return addressService.updateForUser(currentUsername(authentication), addressId, toAddress(request));
    }

    @DeleteMapping("/{addressId}")
    public void delete(Authentication authentication, @PathVariable Long addressId) {
        addressService.deleteForUser(currentUsername(authentication), addressId);
    }

    private String currentUsername(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getUsername();
        }
        return authentication.getName();
    }

    private Address toAddress(AddressRequest request) {
        Address address = new Address();
        address.setBuildingName(request.getBuildingName());
        address.setStreet(request.getStreet());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setCountry(request.getCountry());
        return address;
    }
}