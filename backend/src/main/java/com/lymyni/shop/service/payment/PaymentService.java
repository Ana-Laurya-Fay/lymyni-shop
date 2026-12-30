package com.lymyni.shop.service.payment;

import com.lymyni.shop.dto.PaymentRequest;
import com.lymyni.shop.dto.PaymentResult;
import java.math.BigDecimal;

/*
 * CASE 2 (spec §12): one interface, two implementations with different business behaviour.
 *   CreditCardPaymentServiceImpl  -> validates card details, approves instantly (order PAID)
 *   BankPaymentServiceImpl        -> validates bank details, transfer clears later (order PENDING)
 * OrderService picks the implementation at runtime from the method the customer chose.
 */
public interface PaymentService {

    // "Verify payment": check the details are valid before anything is written
    void validateDetails(PaymentRequest request);

    // "Process payment": charge the amount due. Throws InsufficientPaymentException if too low.
    PaymentResult processPayment(PaymentRequest request, BigDecimal amountDue);
}
