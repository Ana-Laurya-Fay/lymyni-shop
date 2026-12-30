package com.lymyni.shop.service.payment;

import com.lymyni.shop.dto.PaymentRequest;
import com.lymyni.shop.dto.PaymentResult;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.InsufficientPaymentException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;

// Bean name "CREDIT_CARD" matches the method value the client sends
@Service("CREDIT_CARD")
public class CreditCardPaymentServiceImpl implements PaymentService {

    @Override
    public void validateDetails(PaymentRequest request) {
        String number = request.cardNumber() == null ? "" : request.cardNumber().replaceAll("[ -]", "");
        if (!number.matches("\\d{13,19}") || !passesLuhn(number)) {
            throw new BadRequestException("Card number is not valid.");
        }
        String expiry = request.cardExpiry() == null ? "" : request.cardExpiry();
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new BadRequestException("Card expiry must be in MM/YY format.");
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3));
        if (YearMonth.of(year, month).isBefore(YearMonth.now())) {
            throw new BadRequestException("This card has expired.");
        }
        if (request.cardCvv() == null || !request.cardCvv().matches("\\d{3}")) {
            throw new BadRequestException("CVV must be 3 digits.");
        }
    }

    @Override
    public PaymentResult processPayment(PaymentRequest request, BigDecimal amountDue) {
        if (request.amount().compareTo(amountDue) < 0) {
            throw new InsufficientPaymentException(
                    "Payment of " + request.amount() + " doesn't cover the total of " + amountDue + ".");
        }
        String digits = request.cardNumber().replaceAll("[ -]", "");
        String last4 = digits.substring(digits.length() - 4);
        // Simulated gateway: card payments are approved instantly, so the order is PAID.
        // Only the last 4 digits are kept, never the full card number.
        return new PaymentResult("CREDIT_CARD", "**** " + last4, "PAID");
    }

    // Luhn checksum: catches mistyped card numbers
    private boolean passesLuhn(String number) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int d = number.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
