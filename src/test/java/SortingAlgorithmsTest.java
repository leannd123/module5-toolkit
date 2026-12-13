import java.util.Arrays;
import java.util.Comparator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for insertion sort, merge sort and quicksort. Arrays.sort is used
 * here only as a reference to check the results.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class SortingAlgorithmsTest
{
    private interface Sorter
    {
        SortMetrics sort(Product[] values, Comparator<Product> comparator);
    }

    private record TestItem(int original, int key)
    {
    }

    private Sorter[] sorters;

    @BeforeEach
    public void setUp()
    {
        sorters = new Sorter[] {
            SortingAlgorithms::insertionSort,
            SortingAlgorithms::mergeSort,
            SortingAlgorithms::quickSort
        };
    }

    private static Product[] expectedOrder(Product[] original, Comparator<Product> comparator)
    {
        Product[] expected = original.clone();
        Arrays.sort(expected, comparator);
        return expected;
    }

    @Test
    public void testEmptyAndSingleElementArrays()
    {
        for (Sorter sorter : sorters)
        {
            Product[] empty = new Product[0];
            SortMetrics metrics = sorter.sort(empty, ProductOrderings.BY_ID);
            assertEquals(0, empty.length);
            assertEquals(0, metrics.comparisons());

            Product only = new Product(1, "Pen", 1.0, 1);
            Product[] single = { only };
            sorter.sort(single, ProductOrderings.BY_ID);
            assertEquals(1, single.length);
            assertSame(only, single[0]);
        }
    }

    @Test
    public void testSortedAndReverseSortedInput()
    {
        for (Sorter sorter : sorters)
        {
            for (DatasetFactory.Distribution distribution : new DatasetFactory.Distribution[] {
                    DatasetFactory.Distribution.SORTED,
                    DatasetFactory.Distribution.REVERSE_SORTED })
            {
                Product[] values = DatasetFactory.create(
                    distribution, 50, 1L, ProductOrderings.BY_ID);
                Product[] expected = expectedOrder(values, ProductOrderings.BY_ID);

                sorter.sort(values, ProductOrderings.BY_ID);

                assertArrayEquals(expected, values);
            }
        }
    }

    @Test
    public void testRandomDataWithEveryProductOrdering()
    {
        @SuppressWarnings("unchecked")
        Comparator<Product>[] orderings = new Comparator[] {
            ProductOrderings.BY_ID,
            ProductOrderings.BY_NAME_THEN_ID,
            ProductOrderings.BY_PRICE_THEN_ID,
            ProductOrderings.BY_QUANTITY_THEN_ID
        };

        for (Sorter sorter : sorters)
        {
            for (Comparator<Product> ordering : orderings)
            {
                Product[] values = DatasetFactory.create(
                    DatasetFactory.Distribution.RANDOM, 200, 7L, ordering);
                Product[] expected = expectedOrder(values, ordering);

                sorter.sort(values, ordering);

                // Every ordering ends with an ID tie-breaker, so the order is unique.
                assertArrayEquals(expected, values);
            }
        }
    }

    @Test
    public void testDuplicateHeavyAndAllEqualInput()
    {
        Comparator<Product> byQuantity = Comparator.comparingInt(Product::quantity);

        for (Sorter sorter : sorters)
        {
            // Many products share a quantity.
            Product[] duplicates = DatasetFactory.create(
                DatasetFactory.Distribution.DUPLICATE_HEAVY, 200, 3L, byQuantity);
            Product[] original = duplicates.clone();
            sorter.sort(duplicates, byQuantity);
            assertSortedPermutation(original, duplicates, byQuantity);

            // Every product has the same quantity.
            Product[] allEqual = new Product[100];
            for (int i = 0; i < allEqual.length; i++)
            {
                allEqual[i] = new Product(i + 1, "Product-" + (i + 1), 1.0, 5);
            }
            Product[] allEqualOriginal = allEqual.clone();
            sorter.sort(allEqual, byQuantity);
            assertSortedPermutation(allEqualOriginal, allEqual, byQuantity);
        }
    }

    @Test
    public void testDescendingComparator()
    {
        Comparator<Product> descending = ProductOrderings.BY_ID.reversed();

        for (Sorter sorter : sorters)
        {
            Product[] values = DatasetFactory.create(
                DatasetFactory.Distribution.RANDOM, 100, 11L, ProductOrderings.BY_ID);
            Product[] expected = expectedOrder(values, descending);

            sorter.sort(values, descending);

            assertArrayEquals(expected, values);
            assertEquals(100, values[0].productId());
        }
    }

    @Test
    public void testInsertionAndMergeSortAreStable()
    {
        Comparator<TestItem> byKey = Comparator.comparingInt(TestItem::key);

        TestItem[] forInsertion = stabilityData();
        TestItem[] forMerge = stabilityData();

        SortingAlgorithms.insertionSort(forInsertion, byKey);
        SortingAlgorithms.mergeSort(forMerge, byKey);

        assertStable(forInsertion);
        assertStable(forMerge);
    }

    @Test
    public void testNullArgumentsAreRejected()
    {
        Product[] values = { new Product(1, "Pen", 1.0, 1) };
        Product target = values[0];

        // Null array.
        assertThrows(NullPointerException.class, () -> SearchAlgorithms.linearSearch(
            null, target, ProductOrderings.BY_ID));
        assertThrows(NullPointerException.class, () -> SearchAlgorithms.binarySearch(
            null, target, ProductOrderings.BY_ID));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.insertionSort(
            null, ProductOrderings.BY_ID));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.mergeSort(
            null, ProductOrderings.BY_ID));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.quickSort(
            null, ProductOrderings.BY_ID));

        // Null comparator.
        assertThrows(NullPointerException.class, () -> SearchAlgorithms.linearSearch(
            values, target, null));
        assertThrows(NullPointerException.class, () -> SearchAlgorithms.binarySearch(
            values, target, null));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.insertionSort(
            values, null));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.mergeSort(
            values, null));
        assertThrows(NullPointerException.class, () -> SortingAlgorithms.quickSort(
            values, null));
    }

    // ---------------------------- helpers ----------------------------

    /** Checks the output is in order and holds exactly the original products. */
    private static void assertSortedPermutation(
            Product[] original, Product[] sorted, Comparator<Product> comparator)
    {
        assertEquals(original.length, sorted.length);

        for (int i = 0; i < sorted.length - 1; i++)
        {
            assertTrue(comparator.compare(sorted[i], sorted[i + 1]) <= 0);
        }

        // Same products, ignoring order (IDs are unique).
        assertArrayEquals(
            expectedOrder(original, ProductOrderings.BY_ID),
            expectedOrder(sorted, ProductOrderings.BY_ID));
    }

    /** 30 items, keys 0, 1, 2 repeating, numbered by their starting position. */
    private static TestItem[] stabilityData()
    {
        TestItem[] items = new TestItem[30];
        for (int i = 0; i < items.length; i++)
        {
            items[i] = new TestItem(i, i % 3);
        }
        return items;
    }

    /** Items with the same key must still be in their original order. */
    private static void assertStable(TestItem[] sorted)
    {
        for (int i = 0; i < sorted.length - 1; i++)
        {
            assertTrue(sorted[i].key() <= sorted[i + 1].key());

            if (sorted[i].key() == sorted[i + 1].key())
            {
                assertTrue(sorted[i].original() < sorted[i + 1].original());
            }
        }
    }
}
