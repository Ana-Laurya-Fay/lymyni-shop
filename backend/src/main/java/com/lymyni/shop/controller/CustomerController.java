package com.lymyni.shop.controller;

import com.lymyni.shop.dto.CustomerRequest;
import com.lymyni.shop.dto.CustomerResponse;
import com.lymyni.shop.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Customers", description = "ADMIN only: manage customers")
@RestController
@RequestMapping("/api/customers")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Not logged in"),
        @ApiResponse(responseCode = "403", description = "Not an ADMIN")
})
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "List all customers")
    @ApiResponse(responseCode = "200", description = "All customers")
    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerService.findAll();
    }

    @Operation(summary = "Get one customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The customer"),
            @ApiResponse(responseCode = "404", description = "No customer with this id")
    })
    @GetMapping("/{id}")
    public CustomerResponse getOne(@PathVariable Long id) {
        return customerService.findById(id);
    }

    @Operation(summary = "Create a customer and their login", description = "username and password are required here.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "400", description = "Invalid input, or missing username/password"),
            @ApiResponse(responseCode = "409", description = "Username or email already taken")
    })
    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse created = customerService.create(request);
        return ResponseEntity.created(URI.create("/api/customers/" + created.id())).body(created);
    }

    @Operation(summary = "Update a customer", description = "username and password are ignored here.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "No customer with this id"),
            @ApiResponse(responseCode = "409", description = "Email already used by another customer")
    })
    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return customerService.update(id, request);
    }

    @Operation(summary = "Delete a customer and their login")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "No customer with this id"),
            @ApiResponse(responseCode = "409", description = "The customer has orders and can't be deleted")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
