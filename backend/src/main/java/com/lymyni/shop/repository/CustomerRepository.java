package com.lymyni.shop.repository;

import com.lymyni.shop.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // The customer profile linked to a login
    Optional<Customer> findByUserUsername(String username);
}
