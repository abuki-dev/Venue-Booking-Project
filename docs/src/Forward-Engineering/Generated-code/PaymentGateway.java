public class PaymentGateway {
    private int gatewayId;
    private String providerName;
    private Payment payment;

    public boolean processTransaction() { return true; }
    public boolean validateCard() { return true; }
}
