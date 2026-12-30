package com.lymyni.shop.controller;

import com.lymyni.shop.dto.ProductRequest;
import com.lymyni.shop.dto.ProductResponse;
import com.lymyni.shop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.List;

// Controllers only handle HTTP: read the request, call the service, return a status + body
@Tag(name = "Products", description = "Stencils and class seats. Browsing is public; changes need ADMIN or VENDOR.")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "List all products", description = "Public: no login needed.")
    @ApiResponse(responseCode = "200", description = "All products, with stock status")
    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.findAll();
    }

    @Operation(summary = "Get one product", description = "Public: no login needed.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The product"),
            @ApiResponse(responseCode = "400", description = "The id is not a number"),
            @ApiResponse(responseCode = "404", description = "No product with this id")
    })
    @GetMapping("/{id}")
    public ProductResponse getOne(@PathVariable Long id) {
        return productService.findById(id);
    }

    @Operation(summary = "Create a product", description = "ADMIN, or a VENDOR for their own shop.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created; the Location header points to it"),
            @ApiResponse(responseCode = "400", description = "Invalid input, or a business rule failed (e.g. a class without a start date)"),
            @ApiResponse(responseCode = "401", description = "Not logged in"),
            @ApiResponse(responseCode = "403", description = "Not ADMIN/VENDOR, or not your shop"),
            @ApiResponse(responseCode = "404", description = "Vendor or category not found"),
            @ApiResponse(responseCode = "409", description = "A product with this SKU already exists")
    })
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request, Principal principal) {
        ProductResponse created = productService.create(request, principal.getName());
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @Operation(summary = "Update a product", description = "ADMIN, or the VENDOR who owns it.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input, or a business rule failed"),
            @ApiResponse(responseCode = "401", description = "Not logged in"),
            @ApiResponse(responseCode = "403", description = "Not ADMIN/VENDOR, or not your product"),
            @ApiResponse(responseCode = "404", description = "Product, vendor or category not found"),
            @ApiResponse(responseCode = "409", description = "Another product already uses this SKU")
    })
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request,
                                  Principal principal) {
        return productService.update(id, request, principal.getName());
    }

    @Operation(summary = "Delete a product", description = "ADMIN, or the VENDOR who owns it.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "401", description = "Not logged in"),
            @ApiResponse(responseCode = "403", description = "Not ADMIN/VENDOR, or not your product"),
            @ApiResponse(responseCode = "404", description = "No product with this id"),
            @ApiResponse(responseCode = "409", description = "The product is already in an order")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        productService.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
