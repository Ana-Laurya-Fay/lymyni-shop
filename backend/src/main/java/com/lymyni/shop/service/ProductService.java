package com.lymyni.shop.service;

import com.lymyni.shop.dto.ProductRequest;
import com.lymyni.shop.dto.ProductResponse;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.ConflictException;
import com.lymyni.shop.exception.ForbiddenOperationException;
import com.lymyni.shop.exception.ResourceNotFoundException;
import com.lymyni.shop.model.AppUser;
import com.lymyni.shop.model.Category;
import com.lymyni.shop.model.Product;
import com.lymyni.shop.model.Vendor;
import com.lymyni.shop.repository.CategoryRepository;
import com.lymyni.shop.repository.ProductRepository;
import com.lymyni.shop.repository.VendorRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * CASE 1 (spec §11): a concrete @Service with no interface.
 * Product management has exactly one correct behaviour, so an interface
 * would add a file without adding a choice.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final VendorRepository vendorRepository;
    private final CategoryRepository categoryRepository;
    private final EntityManager entityManager;
    private final CurrentUserService currentUserService;

    public ProductService(ProductRepository productRepository,
                          VendorRepository vendorRepository,
                          CategoryRepository categoryRepository,
                          EntityManager entityManager,
                          CurrentUserService currentUserService) {
        this.productRepository = productRepository;
        this.vendorRepository = vendorRepository;
        this.categoryRepository = categoryRepository;
        this.entityManager = entityManager;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request, String username) {
        // A VENDOR can only add products to their own shop
        Vendor ownVendor = ownVendorIfVendor(username);
        if (ownVendor != null && !ownVendor.getId().equals(request.vendorId())) {
            throw new ForbiddenOperationException("Vendors can only add products to their own shop.");
        }
        if (productRepository.existsBySku(request.sku())) {
            throw new ConflictException("A product with SKU " + request.sku() + " already exists.");
        }
        Product product = new Product();
        applyRequest(product, request);
        Product saved = productRepository.saveAndFlush(product);
        entityManager.refresh(saved); // re-read the row so we get the status set by the trigger
        return ProductResponse.from(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request, String username) {
        Product product = getProduct(id);
        // A VENDOR can only change their own products, and can't move them to another vendor
        Vendor ownVendor = ownVendorIfVendor(username);
        if (ownVendor != null && (!product.getVendor().getId().equals(ownVendor.getId())
                || !ownVendor.getId().equals(request.vendorId()))) {
            throw new ForbiddenOperationException("You can only change your own products.");
        }
        if (!product.getSku().equals(request.sku()) && productRepository.existsBySku(request.sku())) {
            throw new ConflictException("A product with SKU " + request.sku() + " already exists.");
        }
        applyRequest(product, request);
        productRepository.saveAndFlush(product);
        entityManager.refresh(product); // the trigger may have changed the status
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id, String username) {
        Product product = getProduct(id);
        Vendor ownVendor = ownVendorIfVendor(username);
        if (ownVendor != null && !product.getVendor().getId().equals(ownVendor.getId())) {
            throw new ForbiddenOperationException("You can only delete your own products.");
        }
        productRepository.delete(product);
        productRepository.flush(); // a product already in an order can't be deleted -> 409
    }

    // Returns the logged-in vendor's profile, or null for an ADMIN (who can manage every product)
    private Vendor ownVendorIfVendor(String username) {
        AppUser user = currentUserService.getUser(username);
        return "VENDOR".equals(user.getRole()) ? currentUserService.getVendor(username) : null;
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    // Business rules live here, not in the controller (spec §10)
    private void applyRequest(Product product, ProductRequest request) {
        Vendor vendor = vendorRepository.findById(request.vendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", request.vendorId()));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));

        if (!vendor.getActive()) {
            throw new BadRequestException("Vendor " + vendor.getName() + " is inactive and can't sell products.");
        }

        boolean isClass = category.getName().toLowerCase().contains("class");
        if (isClass && (request.level() == null || request.startsAt() == null)) {
            throw new BadRequestException("A class needs a level and a start date and time.");
        }
        if (!isClass && (request.level() != null || request.startsAt() != null)) {
            throw new BadRequestException("A stencil can't have a level or a start date.");
        }

        product.setVendor(vendor);
        product.setCategory(category);
        product.setSku(request.sku().trim());
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setLevel(request.level());
        product.setStartsAt(request.startsAt());
    }
}
