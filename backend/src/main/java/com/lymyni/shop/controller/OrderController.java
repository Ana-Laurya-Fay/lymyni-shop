package com.lymyni.shop.controller;

import com.lymyni.shop.dto.OrderRequest;
import com.lymyni.shop.dto.OrderResponse;
import com.lymyni.shop.service.OrderService;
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

@Tag(name = "Orders", description = "The purchase transaction: order, items, inventory, invoice and payment, all or nothing")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "List orders",
            description = "ADMIN: every order. CUSTOMER: their own. VENDOR: orders containing their products.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The orders this user may see"),
            @ApiResponse(responseCode = "401", description = "Not logged in")
    })
    @GetMapping
    public List<OrderResponse> getAll(Principal principal) {
        return orderService.findAllFor(principal.getName());
    }

    @Operation(summary = "Get one order, with its invoice and payment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The order"),
            @ApiResponse(responseCode = "401", description = "Not logged in"),
            @ApiResponse(responseCode = "403", description = "Not your order"),
            @ApiResponse(responseCode = "404", description = "No order with this id")
    })
    @GetMapping("/{id}")
    public OrderResponse getOne(@PathVariable Long id, Principal principal) {
        return orderService.findByIdFor(id, principal.getName());
    }

    // Called from the controller (another bean), so @Transactional on placeOrder applies
    @Operation(summary = "Place an order (the purchase transaction)",
            description = "CUSTOMER only. One transaction: if any step fails, nothing is saved (ROLLBACK). "
                    + "Payment method CREDIT_CARD needs cardNumber, cardExpiry (MM/YY), cardCvv. "
                    + "BANK needs institutionNumber (3 digits), transitNumber (5), accountNumber (7-12).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "COMMIT: order, items, invoice and payment saved; stock updated"),
            @ApiResponse(responseCode = "400", description = "ROLLBACK: invalid input, invalid payment details, or insufficient payment"),
            @ApiResponse(responseCode = "401", description = "Not logged in"),
            @ApiResponse(responseCode = "403", description = "Not a CUSTOMER, or ordering for someone else"),
            @ApiResponse(responseCode = "404", description = "ROLLBACK: a product doesn't exist"),
            @ApiResponse(responseCode = "409", description = "ROLLBACK: insufficient inventory (not enough stock or class spots)")
    })
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request, Principal principal) {
        OrderResponse created = orderService.placeOrder(request, principal.getName());
        return ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created);
    }
}
