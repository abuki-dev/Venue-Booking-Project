package evbms.model;

import evbms.util.Validator;
import java.util.Objects;

/**
 * Optional add-on service or equipment offered by a venue.
 */
public class AddOn {
    private String addOnId;
    private String name;
    private double price;

    /**
     * Default no-arg constructor.
     */
    public AddOn() {
    }

    /**
     * Full constructor.
     *
     * @param addOnId unique add-on ID
     * @param name    add-on name
     * @param price   add-on price (>= 0)
     */
    public AddOn(String addOnId, String name, double price) {
        setAddOnId(addOnId);
        setName(name);
        setPrice(price);
    }

    public String getAddOnId() {
        return addOnId;
    }

    public void setAddOnId(String addOnId) {
        this.addOnId = Validator.requireNonBlank(addOnId, "AddOn ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "AddOn name");
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        Validator.requireNonNegative(price, "AddOn price");
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AddOn)) {
            return false;
        }
        AddOn addOn = (AddOn) o;
        return Objects.equals(addOnId, addOn.addOnId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(addOnId);
    }

    @Override
    public String toString() {
        return "AddOn{addOnId='" + addOnId + "', name='" + name + "', price=" + price + "}";
    }
}
