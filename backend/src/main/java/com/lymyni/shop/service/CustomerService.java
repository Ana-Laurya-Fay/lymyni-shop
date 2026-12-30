package com.lymyni.shop.service;

import com.lymyni.shop.dto.CustomerRequest;
import com.lymyni.shop.dto.CustomerResponse;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.ConflictException;
import com.lymyni.shop.exception.ResourceNotFoundException;
import com.lymyni.shop.model.AppUser;
import com.lymyni.shop.model.Customer;
import com.lymyni.shop.repository.AppUserRepository;
import com.lymyni.shop.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository,
                           AppUserRepository appUserRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return CustomerResponse.from(getCustomer(id));
    }

    // Creates the customer AND their login in one transaction: both or neither
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            throw new BadRequestException("Username and password are required to create a customer.");
        }
        if (appUserRepository.findByUsername(request.username()).isPresent()) {
            throw new ConflictException("Username " + request.username() + " is already taken.");
        }
        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password())); // BCrypt, never plain text
        user.setRole("CUSTOMER");
        appUserRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        applyRequest(customer, request);
        return CustomerResponse.from(customerRepository.saveAndFlush(customer));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getCustomer(id);
        applyRequest(customer, request);
        return CustomerResponse.from(customerRepository.saveAndFlush(customer));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = getCustomer(id);
        AppUser user = customer.getUser();
        customerRepository.delete(customer);
        appUserRepository.delete(user);
        customerRepository.flush(); // a customer with orders can't be deleted -> 409
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private void applyRequest(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(request.email().trim());
        customer.setPhone(request.phone());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
