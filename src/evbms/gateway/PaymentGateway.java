package evbms.gateway;

/**
 * Payment gateway abstraction for verifying transactions and processing refunds.
 */
public interface PaymentGateway {
    /**
     * Verifies a payment transaction with the external provider.
     *
     * @param txId   transaction identifier
     * @param amount payment amount
     * @return true if verified, false if declined
     */
    boolean verifyTransaction(String txId, double amount);

    /**
     * Processes a refund through the external provider.
     *
     * @param txId   original transaction identifier
     * @param amount refund amount
     * @return true if refund succeeded
     */
    boolean refund(String txId, double amount);
}
