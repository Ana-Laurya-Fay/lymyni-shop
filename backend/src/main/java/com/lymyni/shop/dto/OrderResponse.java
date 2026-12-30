package com.lymyni.shop.dto;

import com.lymyni.shop.model.Invoice;
import com.lymyni.shop.model.Order;
import com.lymyni.shop.model.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// The transaction result shown to the user: order, items, invoice and payment together
public record OrderResponse(
        Long id,
        LocalDateTime orderDate,
        String status,
        BigDecimal total,
        Long customerId,
        String customerName,
        List<OrderItemResponse> items,
        String invoiceNumber,
        String paymentMethod,
        String paymentReference
) {
    public static OrderResponse from(Order order, Invoice invoice, List<Payment> payments) {
        Payment payment = payments.isEmpty() ? null : payments.get(0);
        return new OrderResponse(
                order.getId(), order.getOrderDate(), order.getStatus(), order.getTotal(),
                order.getCustomer().getId(),
                order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                invoice == null ? null : invoice.getInvoiceNumber(),
                payment == null ? null : payment.getMethod(),
                payment == null ? null : payment.getReference());
    }
}
