import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Product record's validation.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class ProductTest
{
    @Test
    public void testInvalidProductDataIsRejected()
    {
        // A valid product is accepted.
        assertDoesNotThrow(() -> new Product(1, "Pen", 1.50, 10));

        // Zero and negative IDs are rejected.
        assertThrows(IllegalArgumentException.class,
            () -> new Product(0, "Pen", 1.50, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new Product(-5, "Pen", 1.50, 10));

        // Null and blank names are rejected.
        assertThrows(IllegalArgumentException.class,
            () -> new Product(1, null, 1.50, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new Product(1, "   ", 1.50, 10));

        // Negative price and negative quantity are rejected.
        assertThrows(IllegalArgumentException.class,
            () -> new Product(1, "Pen", -0.01, 10));
        assertThrows(IllegalArgumentException.class,
            () -> new Product(1, "Pen", 1.50, -1));
    }
}
