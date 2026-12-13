import java.util.Comparator;
import java.util.Objects;
import java.util.Random;

/**
 * Creates reproducible Product datasets for testing and experiments.
 * The same size, seed and comparator always produce the same data, so
 * results can be repeated. Product IDs are always unique (1 to size).
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DatasetFactory
{
    /** The five input orderings used in the experiments. */
    public enum Distribution
    {
        SORTED,
        REVERSE_SORTED,
        RANDOM,
        NEARLY_SORTED,
        DUPLICATE_HEAVY
    }

    private DatasetFactory()
    {
    }

    /**
     * Builds a new array of products.
     *
     * <ul>
     *   <li>RANDOM: shuffled IDs, wide range of quantities.</li>
     *   <li>DUPLICATE_HEAVY: like RANDOM but quantity is only 0 to 9, so
     *       many products share a quantity.</li>
     *   <li>SORTED: random data sorted by the comparator.</li>
     *   <li>REVERSE_SORTED: SORTED data in the opposite order.</li>
     *   <li>NEARLY_SORTED: SORTED data followed by size / 20 random swap
     *       attempts (at least 1), so the number of attempts is about 5% of
     *       the number of elements. Each attempt picks two random positions
     *       and exchanges them. This does not mean exactly 5% of positions
     *       change: one swap can move up to 2 elements, an attempt that
     *       picks the same position twice changes nothing, and positions
     *       can be picked more than once. Arrays with fewer than 2
     *       elements are returned unchanged.</li>
     * </ul>
     *
     * @param distribution the input ordering wanted
     * @param size         number of products; must not be negative
     * @param seed         random seed (same seed gives the same data)
     * @param comparator   defines "sorted" for SORTED, REVERSE_SORTED and
     *                     NEARLY_SORTED; must not be null
     * @return a new array that the caller owns
     */
    public static Product[] create(
            Distribution distribution,
            int size,
            long seed,
            Comparator<Product> comparator)
    {
        Objects.requireNonNull(distribution, "distribution must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        if (size < 0)
        {
            throw new IllegalArgumentException("size must not be negative");
        }

        return switch (distribution)
        {
            case RANDOM -> randomProducts(size, seed, Math.max(size * 4, 1));
            case DUPLICATE_HEAVY -> randomProducts(size, seed, 10);
            case SORTED -> sortedProducts(size, seed, comparator);
            case REVERSE_SORTED -> reverse(sortedProducts(size, seed, comparator));
            case NEARLY_SORTED -> nearlySorted(sortedProducts(size, seed, comparator), seed);
        };
    }

    private static Product[] randomProducts(int size, long seed, int quantityRange)
    {
        Random random = new Random(seed);

        // Shuffle the IDs 1..size so every ID is unique but the order is random.
        int[] ids = new int[size];
        for (int i = 0; i < size; i++)
        {
            ids[i] = i + 1;
        }
        for (int i = size - 1; i > 0; i--)
        {
            int j = random.nextInt(i + 1);
            int temporary = ids[i];
            ids[i] = ids[j];
            ids[j] = temporary;
        }

        Product[] products = new Product[size];
        for (int i = 0; i < size; i++)
        {
            products[i] = new Product(
                ids[i],
                "Product-" + ids[i],
                random.nextInt(50_000) / 100.0,
                random.nextInt(quantityRange));
        }

        return products;
    }

    private static Product[] sortedProducts(
            int size, long seed, Comparator<Product> comparator)
    {
        Product[] products = randomProducts(size, seed, Math.max(size * 4, 1));
        SortingAlgorithms.mergeSort(products, comparator);
        return products;
    }

    private static Product[] reverse(Product[] products)
    {
        for (int i = 0, j = products.length - 1; i < j; i++, j--)
        {
            Product temporary = products[i];
            products[i] = products[j];
            products[j] = temporary;
        }

        return products;
    }

    private static Product[] nearlySorted(Product[] products, long seed)
    {
        if (products.length < 2)
        {
            return products;
        }

        Random random = new Random(seed + 1);
        int exchanges = Math.max(1, products.length / 20);

        for (int i = 0; i < exchanges; i++)
        {
            int first = random.nextInt(products.length);
            int second = random.nextInt(products.length);

            Product temporary = products[first];
            products[first] = products[second];
            products[second] = temporary;
        }

        return products;
    }
}
