package com.lymyni.shop.service;

import com.lymyni.shop.dto.MeResponse;
import com.lymyni.shop.exception.ForbiddenOperationException;
import com.lymyni.shop.model.AppUser;
import com.lymyni.shop.model.Customer;
import com.lymyni.shop.model.Vendor;
import com.lymyni.shop.repository.AppUserRepository;
import com.lymyni.shop.repository.CustomerRepository;
import com.lymyni.shop.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Looks up the logged-in user's account and profile (customer or vendor)
@Service
public class CurrentUserService {

    private final AppUserRepository appUserRepository;
    private final CustomerRepository customerRepository;
    private final VendorRepository vendorRepository;

    public CurrentUserService(AppUserRepository appUserRepository,
                              CustomerRepository customerRepository,
                              VendorRepository vendorRepository) {
        this.appUserRepository = appUserRepository;
        this.customerRepository = customerRepository;
        this.vendorRepository = vendorRepository;
    }

    public AppUser getUser(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ForbiddenOperationException("Unknown user."));
    }

    public Customer getCustomer(String username) {
        return customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ForbiddenOperationException("Only customers can do this."));
    }

    public Vendor getVendor(String username) {
        return vendorRepository.findByUserUsername(username)
                .orElseThrow(() -> new ForbiddenOperationException("This account isn't linked to a vendor."));
    }

    @Transactional(readOnly = true)
    public MeResponse me(String username) {
        AppUser user = getUser(username);
        Long customerId = customerRepository.findByUserUsername(username).map(Customer::getId).orElse(null);
        Long vendorId = vendorRepository.findByUserUsername(username).map(Vendor::getId).orElse(null);
        return new MeResponse(user.getUsername(), user.getRole(), customerId, vendorId);
    }
}
