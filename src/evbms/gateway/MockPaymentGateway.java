package evbms.gateway;

import evbms.exception.GatewayException;
import java.util.regex.Pattern;

/**
 * Simulated payment gateway for console testing and verification.
 */
public class MockPaymentGateway implements PaymentGateway {
    private static final Pattern TX_PATTERN = Pattern.compile("^[A-Z0-9]{8,20}$");

    @Override
    public boolean verifyTransaction(String txId, double amount) {
        if (txId == null) {
            return false;
        }
        String normalized = txId.trim().toUpperCase();
        if (normalized.startsWith("ERR")) {
            throw new GatewayException("Payment gateway is temporarily unavailable. Please retry.");
        }
        if (!TX_PATTERN.matcher(normalized).matches()) {
            return false;
        }
        if (normalized.startsWith("FAIL")) {
            return false;
        }
        return amount > 0;
    }

    @Override
    public boolean refund(String txId, double amount) {
        if (txId == null || amount <= 0) {
            return false;
        }
        String normalized = txId.trim().toUpperCase();
        if (normalized.startsWith("ERR")) {
            throw new GatewayException("Payment gateway is temporarily unavailable during refund.");
        }
        return !normalized.startsWith("NOREFUND");
    }
}
