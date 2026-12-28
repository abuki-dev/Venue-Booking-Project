public interface PaymentGateway {

    boolean verifyTransaction(String txnId, double amount);

    boolean refund(String txnId, double amount);
}
