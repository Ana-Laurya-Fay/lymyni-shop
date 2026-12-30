package com.lymyni.shop.controller;

import com.lymyni.shop.dto.VendorRequest;
import com.lymyni.shop.dto.VendorResponse;
import com.lymyni.shop.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Vendors", description = "ADMIN only: add, update, activate/deactivate vendors")
@RestController
@RequestMapping("/api/vendors")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Not logged in"),
        @ApiResponse(responseCode = "403", description = "Not an ADMIN")
})
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @Operation(summary = "List all vendors")
    @ApiResponse(responseCode = "200", description = "All vendors")
    @GetMapping
    public List<VendorResponse> getAll() {
        return vendorService.findAll();
    }

    @Operation(summary = "Get one vendor")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The vendor"),
            @ApiResponse(responseCode = "404", description = "No vendor with this id")
    })
    @GetMapping("/{id}")
    public VendorResponse getOne(@PathVariable Long id) {
        return vendorService.findById(id);
    }

    @Operation(summary = "Create a vendor and their login", description = "username and password are required here.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "400", description = "Invalid input, or missing username/password"),
            @ApiResponse(responseCode = "409", description = "Username or email already taken")
    })
    @PostMapping
    public ResponseEntity<VendorResponse> create(@Valid @RequestBody VendorRequest request) {
        VendorResponse created = vendorService.create(request);
        return ResponseEntity.created(URI.create("/api/vendors/" + created.id())).body(created);
    }

    @Operation(summary = "Update a vendor", description = "username and password are ignored here.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "No vendor with this id"),
            @ApiResponse(responseCode = "409", description = "Email already used by another vendor")
    })
    @PutMapping("/{id}")
    public VendorResponse update(@PathVariable Long id, @Valid @RequestBody VendorRequest request) {
        return vendorService.update(id, request);
    }

    @Operation(summary = "Activate or deactivate a vendor", description = "Example: /api/vendors/3/active?value=false")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "404", description = "No vendor with this id")
    })
    @PatchMapping("/{id}/active")
    public VendorResponse setActive(@PathVariable Long id, @RequestParam boolean value) {
        return vendorService.setActive(id, value);
    }

    @Operation(summary = "Delete a vendor and their login")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "No vendor with this id"),
            @ApiResponse(responseCode = "409", description = "The vendor still has products: deactivate instead")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vendorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
