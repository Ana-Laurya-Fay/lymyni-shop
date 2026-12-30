package com.lymyni.shop.service;

import com.lymyni.shop.dto.*;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.ForbiddenOperationException;
import com.lymyni.shop.exception.InsufficientInventoryException;
import com.lymyni.shop.exception.ResourceNotFoundException;
import com.lymyni.shop.model.*;
import com.lymyni.shop.repository.*;
import com.lymyni.shop.service.payment.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    // Spring injects EVERY PaymentService, keyed by bean name: "CREDIT_CARD" and "BANK".
    // This is how Spring selects the implementation at runtime (spec §12).
    private final Map<String, PaymentService> paymentServices;
    private final CurrentUserService currentUserService;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        InvoiceRepository invoiceRepository,
                        PaymentRepository paymentRepository,
                        Map<String, PaymentService> paymentServices,
                        CurrentUserService currentUserService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.paymentServices = paymentServices;
        this.currentUserService = currentUserService;
    }

    /*
     * THE PURCHASE TRANSACTION (spec §13, §14, §32).
     * Everything below is ONE database transaction. If any step throws, Spring rolls
     * back every change: no order, no items, no stock change, no invoice, no payment.
     */
    @Transactional
    public OrderResponse placeOrder(OrderRequest request, String username) {

        // 1. Verify the customer: always the logged-in customer
        Customer customer = currentUserService.getCustomer(username);
        if (request.customerId() != null && !request.customerId().equals(customer.getId())) {
            throw new ForbiddenOperationException("You can only place orders for yourself.");
        }

        // 2. Merge duplicate lines (2 + 1 of the same stencil = 3)
        Map<Long, Integer> quantities = new TreeMap<>();
        for (OrderLineRequest line : request.items()) {
            quantities.merge(line.productId(), line.quantity(), Integer::sum);
        }

        // 3. Verify the products AND lock their rows (pessimistic lock, spec §15).
        //    A second customer buying the same items waits here until we commit or roll back.
        List<Product> products = productRepository.findAllByIdForUpdate(new ArrayList<>(quantities.keySet()));
        Map<Long, Product> productsById = new HashMap<>();
        for (Product p : products) {
            productsById.put(p.getId(), p);
        }
        for (Long productId : quantities.keySet()) {
            if (!productsById.containsKey(productId)) {
                throw new ResourceNotFoundException("Product", productId);
            }
        }

        // 4. Choose the payment implementation and verify the payment details
        PaymentService paymentService = paymentServices.get(request.payment().method());
        if (paymentService == null) {
            throw new BadRequestException("Unknown payment method: " + request.payment().method());
        }
        paymentService.validateDetails(request.payment());

        // 5. Create the order, its items, update inventory and calculate the total
        Order order = new Order();
        order.setCustomer(customer);
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Product product = productsById.get(entry.getKey());
            int wanted = entry.getValue();

            // Check inventory (stock for stencils, spots left for classes)
            if (product.getQuantity() < wanted) {
                throw new InsufficientInventoryException(
                        "Only " + product.getQuantity() + " left of " + product.getName()
                        + " (you asked for " + wanted + ").");
            }

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(wanted);
            item.setUnitPrice(product.getPrice()); // price at time of purchase
            order.addItem(item);

            product.setQuantity(product.getQuantity() - wanted); // update inventory
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(wanted)));
        }
        total = total.setScale(2, RoundingMode.HALF_UP); // BigDecimal for money, never double
        order.setTotal(total);

        orderRepository.save(order);
        orderRepository.flush(); // the INSERTs and stock UPDATEs really run in SQL Server now...

        // 6. Process the payment. If it fails, the SQL above is ROLLED BACK.
        PaymentResult result = paymentService.processPayment(request.payment(), total);
        order.setStatus(result.orderStatus());

        // 7. Create the invoice
        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setInvoiceNumber("INV-" + Year.now() + "-" + String.format("%06d", order.getId()));
        invoice.setAmount(total);
        invoiceRepository.save(invoice);

        // 8. Record the payment
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(result.method());
        payment.setAmount(total);
        payment.setReference(result.reference());
        paymentRepository.save(payment);

        // 9. Method returns normally -> Spring COMMITS everything at once
        return OrderResponse.from(order, invoice, List.of(payment));
    }

    // ADMIN sees every order, CUSTOMER their own, VENDOR the ones containing their products
    @Transactional(readOnly = true)
    public List<OrderResponse> findAllFor(String username) {
        String role = currentUserService.getUser(username).getRole();
        List<Order> orders = switch (role) {
            case "ADMIN" -> orderRepository.findAll();
            case "CUSTOMER" -> orderRepository.findByCustomerUserUsername(username);
            case "VENDOR" -> orderRepository.findDistinctByItemsProductVendorUserUsername(username);
            default -> List.of();
        };
        return orders.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findByIdFor(Long id, String username) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        if (!canView(order, username)) {
            throw new ForbiddenOperationException("You can only view your own orders.");
        }
        return toResponse(order);
    }

    private boolean canView(Order order, String username) {
        String role = currentUserService.getUser(username).getRole();
        return switch (role) {
            case "ADMIN" -> true;
            case "CUSTOMER" -> order.getCustomer().getUser().getUsername().equals(username);
            case "VENDOR" -> order.getItems().stream()
                    .anyMatch(i -> i.getProduct().getVendor().getUser().getUsername().equals(username));
            default -> false;
        };
    }

    private OrderResponse toResponse(Order order) {
        Invoice invoice = invoiceRepository.findByOrderId(order.getId()).orElse(null);
        return OrderResponse.from(order, invoice, paymentRepository.findByOrderId(order.getId()));
    }
}
