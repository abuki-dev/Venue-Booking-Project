public class PaymentGateway {
    private int gatewayId;
    private String providerName;
    private Payment payment;

    public PaymentGateway() {}

    public PaymentGateway(int gatewayId, String providerName) {
        this.gatewayId = gatewayId;
        this.providerName = providerName;
    }

    public int getGatewayId() { return gatewayId; }
    public void setGatewayId(int gatewayId) { this.gatewayId = gatewayId; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public boolean processTransaction() { return true; }
    public boolean validateCard() { return true; }
}
