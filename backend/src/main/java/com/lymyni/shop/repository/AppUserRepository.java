package com.lymyni.shop.repository;

import com.lymyni.shop.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Used by Spring Security to load a user at login
    Optional<AppUser> findByUsername(String username);
}
