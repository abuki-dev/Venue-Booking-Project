package evbms.model;

import java.util.Objects;

/**
 * Configuration for whether a PaymentMethod is enabled by Admin.
 */
public class PaymentOption {
    private PaymentMethod method;
    private boolean enabled = true;

    /**
     * Default no-arg constructor.
     */
    public PaymentOption() {
    }

    /**
     * Full constructor.
     *
     * @param method  payment method
     * @param enabled enabled flag
     */
    public PaymentOption(PaymentMethod method, boolean enabled) {
        this.method = method;
        this.enabled = enabled;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentOption)) {
            return false;
        }
        PaymentOption that = (PaymentOption) o;
        return method == that.method;
    }

    @Override
    public int hashCode() {
        return Objects.hash(method);
    }

    @Override
    public String toString() {
        return "PaymentOption{method=" + method + ", enabled=" + enabled + "}";
    }
}
