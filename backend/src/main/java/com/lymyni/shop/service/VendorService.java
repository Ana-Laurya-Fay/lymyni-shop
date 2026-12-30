package com.lymyni.shop.service;

import com.lymyni.shop.dto.VendorRequest;
import com.lymyni.shop.dto.VendorResponse;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.ConflictException;
import com.lymyni.shop.exception.ResourceNotFoundException;
import com.lymyni.shop.model.AppUser;
import com.lymyni.shop.model.Vendor;
import com.lymyni.shop.repository.AppUserRepository;
import com.lymyni.shop.repository.VendorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public VendorService(VendorRepository vendorRepository,
                         AppUserRepository appUserRepository,
                         PasswordEncoder passwordEncoder) {
        this.vendorRepository = vendorRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> findAll() {
        return vendorRepository.findAll().stream().map(VendorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VendorResponse findById(Long id) {
        return VendorResponse.from(getVendor(id));
    }

    // Creates the vendor AND their login in one transaction: both or neither
    @Transactional
    public VendorResponse create(VendorRequest request) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            throw new BadRequestException("Username and password are required to create a vendor.");
        }
        if (appUserRepository.findByUsername(request.username()).isPresent()) {
            throw new ConflictException("Username " + request.username() + " is already taken.");
        }
        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password())); // BCrypt, never plain text
        user.setRole("VENDOR");
        appUserRepository.save(user);

        Vendor vendor = new Vendor();
        vendor.setUser(user);
        vendor.setName(request.name().trim());
        vendor.setEmail(request.email().trim());
        vendor.setActive(request.active() == null ? Boolean.TRUE : request.active());
        return VendorResponse.from(vendorRepository.saveAndFlush(vendor));
    }

    @Transactional
    public VendorResponse update(Long id, VendorRequest request) {
        Vendor vendor = getVendor(id);
        vendor.setName(request.name().trim());
        vendor.setEmail(request.email().trim());
        if (request.active() != null) {
            vendor.setActive(request.active());
        }
        return VendorResponse.from(vendorRepository.saveAndFlush(vendor));
    }

    // Admin can activate / deactivate a vendor (spec §16)
    @Transactional
    public VendorResponse setActive(Long id, boolean active) {
        Vendor vendor = getVendor(id);
        vendor.setActive(active);
        vendor.getUser().setEnabled(active); // an inactive vendor can't log in either
        return VendorResponse.from(vendor);
    }

    @Transactional
    public void delete(Long id) {
        Vendor vendor = getVendor(id);
        AppUser user = vendor.getUser();
        vendorRepository.delete(vendor);
        appUserRepository.delete(user);
        vendorRepository.flush(); // a vendor who still has products can't be deleted -> 409
    }

    private Vendor getVendor(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", id));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
