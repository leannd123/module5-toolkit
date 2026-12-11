/**
 * An immutable product record used by the search and sort toolkit.
 *
 * @param productId unique positive identifier
 * @param name      product name; must not be null or blank
 * @param price     unit price; must not be negative
 * @param quantity  stock on hand; must not be negative
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record Product(
        int productId,
        String name,
        double price,
        int quantity)
{
    /**
     * Validates every field when a Product is created.
     *
     * @throws IllegalArgumentException if any field is invalid
     */
    public Product
    {
        if (productId <= 0)
        {
            throw new IllegalArgumentException(
                "productId must be positive");
        }

        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException(
                "name must not be null or blank");
        }

        if (price < 0.0)
        {
            throw new IllegalArgumentException(
                "price must not be negative");
        }

        if (quantity < 0)
        {
            throw new IllegalArgumentException(
                "quantity must not be negative");
        }
    }
}
