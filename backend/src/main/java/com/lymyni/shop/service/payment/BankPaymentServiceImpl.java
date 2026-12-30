package com.lymyni.shop.service.payment;

import com.lymyni.shop.dto.PaymentRequest;
import com.lymyni.shop.dto.PaymentResult;
import com.lymyni.shop.exception.BadRequestException;
import com.lymyni.shop.exception.InsufficientPaymentException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

// Bean name "BANK" matches the method value the client sends
@Service("BANK")
public class BankPaymentServiceImpl implements PaymentService {

    @Override
    public void validateDetails(PaymentRequest request) {
        if (request.institutionNumber() == null || !request.institutionNumber().matches("\\d{3}")) {
            throw new BadRequestException("Institution number must be 3 digits.");
        }
        if (request.transitNumber() == null || !request.transitNumber().matches("\\d{5}")) {
            throw new BadRequestException("Transit number must be 5 digits.");
        }
        if (request.accountNumber() == null || !request.accountNumber().matches("\\d{7,12}")) {
            throw new BadRequestException("Account number must be 7 to 12 digits.");
        }
    }

    @Override
    public PaymentResult processPayment(PaymentRequest request, BigDecimal amountDue) {
        if (request.amount().compareTo(amountDue) < 0) {
            throw new InsufficientPaymentException(
                    "Transfer of " + request.amount() + " doesn't cover the total of " + amountDue + ".");
        }
        String account = request.accountNumber();
        String last3 = account.substring(account.length() - 3);
        // Simulated transfer: bank payments take time to clear, so the order stays PENDING.
        return new PaymentResult("BANK", "Acct ****" + last3, "PENDING");
    }
}
