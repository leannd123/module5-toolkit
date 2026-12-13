import java.util.Comparator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for linear and binary search.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class SearchAlgorithmsTest
{
    private Product[] sortedById;   // IDs 10, 20, ... 100

    @BeforeEach
    public void setUp()
    {
        sortedById = new Product[10];
        for (int i = 0; i < sortedById.length; i++)
        {
            sortedById[i] = product((i + 1) * 10, i + 1);
        }
    }

    private static Product product(int id, int quantity)
    {
        return new Product(id, "Product-" + id, 1.0, quantity);
    }

    @Test
    public void testEmptyAndSingleElementArrays()
    {
        Product[] empty = new Product[0];
        Product target = product(10, 1);

        SearchMetrics linear = SearchAlgorithms.linearSearch(
            empty, target, ProductOrderings.BY_ID);
        SearchMetrics binary = SearchAlgorithms.binarySearch(
            empty, target, ProductOrderings.BY_ID);
        assertEquals(-1, linear.index());
        assertEquals(-1, binary.index());
        assertEquals(0, linear.comparisons());
        assertEquals(0, binary.comparisons());

        Product[] single = { product(10, 1) };

        assertEquals(0, SearchAlgorithms.linearSearch(
            single, target, ProductOrderings.BY_ID).index());
        assertEquals(0, SearchAlgorithms.binarySearch(
            single, target, ProductOrderings.BY_ID).index());
        assertEquals(-1, SearchAlgorithms.linearSearch(
            single, product(20, 1), ProductOrderings.BY_ID).index());
        assertEquals(-1, SearchAlgorithms.binarySearch(
            single, product(20, 1), ProductOrderings.BY_ID).index());
    }

    @Test
    public void testFindsFirstMiddleAndLastElements()
    {
        int[] ids = { 10, 50, 100 };
        int[] expectedIndexes = { 0, 4, 9 };

        for (int i = 0; i < ids.length; i++)
        {
            Product target = product(ids[i], 1);

            SearchMetrics linear = SearchAlgorithms.linearSearch(
                sortedById, target, ProductOrderings.BY_ID);
            SearchMetrics binary = SearchAlgorithms.binarySearch(
                sortedById, target, ProductOrderings.BY_ID);

            assertEquals(expectedIndexes[i], linear.index());
            assertEquals(expectedIndexes[i], binary.index());
        }

        // Linear search checks every element to reach the last one;
        // binary search needs at most 4 comparisons for 10 elements.
        Product last = product(100, 1);
        assertEquals(10, SearchAlgorithms.linearSearch(
            sortedById, last, ProductOrderings.BY_ID).comparisons());
        assertTrue(SearchAlgorithms.binarySearch(
            sortedById, last, ProductOrderings.BY_ID).comparisons() <= 4);
    }

    @Test
    public void testMissingTargetReturnsMinusOne()
    {
        // Below the smallest, between two values, above the largest.
        int[] missingIds = { 5, 55, 105 };

        for (int id : missingIds)
        {
            Product target = product(id, 1);

            SearchMetrics linear = SearchAlgorithms.linearSearch(
                sortedById, target, ProductOrderings.BY_ID);
            SearchMetrics binary = SearchAlgorithms.binarySearch(
                sortedById, target, ProductOrderings.BY_ID);

            assertEquals(-1, linear.index());
            assertEquals(-1, binary.index());
            assertEquals(10, linear.comparisons());
            assertTrue(binary.comparisons() <= 4);
        }
    }

    @Test
    public void testDuplicateMatchesLinearReturnsFirst()
    {
        // Compare by quantity only, so three products are equivalent.
        Comparator<Product> byQuantity = Comparator.comparingInt(Product::quantity);
        Product[] values = {
            product(1, 1), product(2, 2), product(3, 2),
            product(4, 2), product(5, 3)
        };
        Product target = product(99, 2);

        SearchMetrics linear = SearchAlgorithms.linearSearch(
            values, target, byQuantity);
        SearchMetrics binary = SearchAlgorithms.binarySearch(
            values, target, byQuantity);

        // Linear search returns the first match.
        assertEquals(1, linear.index());

        // Binary search may return any match, but it must be a real match.
        assertTrue(binary.index() >= 1 && binary.index() <= 3);
        assertEquals(2, values[binary.index()].quantity());
    }
}
