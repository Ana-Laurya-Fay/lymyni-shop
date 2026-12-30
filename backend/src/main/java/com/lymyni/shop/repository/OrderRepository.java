package com.lymyni.shop.repository;

import com.lymyni.shop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // CUSTOMER: their own orders
    List<Order> findByCustomerUserUsername(String username);

    // VENDOR: orders that contain at least one of their products
    List<Order> findDistinctByItemsProductVendorUserUsername(String username);
}
