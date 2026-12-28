package evbms.model;

import evbms.util.Validator;
import java.util.Objects;

/**
 * Category for classifying venues (e.g., Conference Hall, Banquet Hall).
 */
public class VenueCategory {
    private String categoryId;
    private String name;

    /**
     * Default no-arg constructor.
     */
    public VenueCategory() {
    }

    /**
     * Full constructor.
     *
     * @param categoryId unique category ID
     * @param name       category name
     */
    public VenueCategory(String categoryId, String name) {
        setCategoryId(categoryId);
        setName(name);
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = Validator.requireNonBlank(categoryId, "Category ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "Category name");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VenueCategory)) {
            return false;
        }
        VenueCategory that = (VenueCategory) o;
        return Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryId);
    }

    @Override
    public String toString() {
        return "VenueCategory{categoryId='" + categoryId + "', name='" + name + "'}";
    }
}
