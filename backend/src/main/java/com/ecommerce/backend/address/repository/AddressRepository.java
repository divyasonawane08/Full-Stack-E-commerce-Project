package com.ecommerce.backend.address.repository;

import com.ecommerce.backend.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findAllByUser_UsernameOrderByCreatedAtDesc(String username);
}