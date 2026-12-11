import java.util.Comparator;

/**
 * Named, reusable orderings for Product records.
 * Every ordering ends with the product ID so that results are
 * deterministic. No ordering compares numbers by subtraction.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class ProductOrderings
{
    private ProductOrderings()
    {
    }

    /** Product ID ascending. Used by operations staff for lookups. */
    public static final Comparator<Product> BY_ID =
        Comparator.comparingInt(Product::productId);

    /**
     * Name ascending (ignoring upper and lower case), then ID.
     * Used for the customer's alphabetical catalog.
     */
    public static final Comparator<Product> BY_NAME_THEN_ID =
        Comparator.comparing(Product::name,
                             String.CASE_INSENSITIVE_ORDER)
                  .thenComparingInt(Product::productId);

    /** Price ascending, then ID. */
    public static final Comparator<Product> BY_PRICE_THEN_ID =
        Comparator.comparingDouble(Product::price)
                  .thenComparingInt(Product::productId);

    /**
     * Quantity ascending, then ID.
     * Used by purchasing staff to find low-stock items.
     */
    public static final Comparator<Product> BY_QUANTITY_THEN_ID =
        Comparator.comparingInt(Product::quantity)
                  .thenComparingInt(Product::productId);
}
