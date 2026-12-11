import java.util.Comparator;
import java.util.Objects;

/**
 * Generic search algorithms. These methods contain no product-specific
 * logic: the caller supplies the ordering through a comparator.
 * Neither method modifies the array and neither prints anything.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class SearchAlgorithms
{
    private SearchAlgorithms()
    {
    }

    /**
     * Linear search. Examines elements from index 0 upward and stops at the
     * first element the comparator treats as equal to the target.
     * The array does not need to be sorted.
     *
     * @param values     the array to search; must not be null
     * @param target     the value to find
     * @param comparator the equivalence rule; must not be null
     * @param <E>        element type
     * @return a SearchMetrics holding the index of the first match (or -1 if
     *         there is none) and the number of comparisons performed
     * @throws NullPointerException if values or comparator is null
     */
    public static <E> SearchMetrics linearSearch(
            E[] values,
            E target,
            Comparator<? super E> comparator)
    {
        Objects.requireNonNull(values, "values must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        long comparisons = 0;

        for (int i = 0; i < values.length; i++)
        {
            comparisons++;

            if (comparator.compare(values[i], target) == 0)
            {
                return new SearchMetrics(i, comparisons);
            }
        }

        return new SearchMetrics(-1, comparisons);
    }

    /**
     * Binary search (iterative).
     *
     * <p>PRECONDITION: the array must already be sorted by the same
     * comparator passed to this method. The direction does not matter: an
     * ascending comparator needs an array sorted ascending, and a descending
     * (reversed) comparator needs an array sorted descending. The method does
     * not check this; if the array is not sorted by this comparator, it may
     * report a present value as missing.</p>
     *
     * <p>When several elements are equivalent to the target, any one of their
     * indexes may be returned.</p>
     *
     * @param values     the array, already sorted by the comparator; must not be null
     * @param target     the value to find
     * @param comparator the same ordering used to sort the array; must not be null
     * @param <E>        element type
     * @return a SearchMetrics holding the index of a match (or -1 if there is
     *         none) and the number of midpoint comparisons performed
     * @throws NullPointerException if values or comparator is null
     */
    public static <E> SearchMetrics binarySearch(
            E[] values,
            E target,
            Comparator<? super E> comparator)
    {
        Objects.requireNonNull(values, "values must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        int low = 0;
        int high = values.length - 1;
        long comparisons = 0;

        while (low <= high)
        {
            int mid = low + (high - low) / 2;

            comparisons++;
            int result = comparator.compare(target, values[mid]);

            if (result == 0)
            {
                return new SearchMetrics(mid, comparisons);
            }
            else if (result < 0)
            {
                high = mid - 1;
            }
            else
            {
                low = mid + 1;
            }
        }

        return new SearchMetrics(-1, comparisons);
    }
}
