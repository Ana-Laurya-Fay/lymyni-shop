package com.lymyni.shop.repository;

import com.lymyni.shop.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

    // The vendor profile linked to a login
    Optional<Vendor> findByUserUsername(String username);
}
