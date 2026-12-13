import java.util.Comparator;
import java.util.Objects;

/**
 * Generic sorting algorithms: insertion sort, merge sort and quicksort.
 * These methods contain no product-specific logic; the caller supplies the
 * ordering through a comparator. All sorts are ascending under the
 * comparator (pass a reversed comparator for descending order). Each method
 * modifies the array it is given and returns a SortMetrics describing the
 * work done. No method prints anything.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class SortingAlgorithms
{
    private SortingAlgorithms()
    {
    }

    // ------------------------------------------------------------------
    // Insertion sort
    // ------------------------------------------------------------------

    /**
     * Insertion sort. Stable: only elements strictly greater than the key
     * are shifted, so comparator-equivalent elements keep their original
     * order. Uses constant auxiliary storage.
     *
     * <p>Metrics: comparisons = comparator calls, shifts = one-position
     * moves, swaps = 0, copies = 0, maximumDepth = 1.</p>
     *
     * @param values     the array to sort in place; must not be null
     * @param comparator the ordering rule; must not be null
     * @param <E>        element type
     * @return the operation counts
     * @throws NullPointerException if values or comparator is null
     */
    public static <E> SortMetrics insertionSort(
            E[] values,
            Comparator<? super E> comparator)
    {
        Objects.requireNonNull(values, "values must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        long comparisons = 0;
        long shifts = 0;

        for (int i = 1; i < values.length; i++)
        {
            E key = values[i];
            int position = i - 1;

            while (position >= 0)
            {
                comparisons++;

                if (comparator.compare(values[position], key) <= 0)
                {
                    break;
                }

                values[position + 1] = values[position];
                shifts++;
                position--;
            }

            values[position + 1] = key;
        }

        return new SortMetrics(comparisons, 0, shifts, 0, 1);
    }

    // ------------------------------------------------------------------
    // Merge sort
    // ------------------------------------------------------------------

    /**
     * Merge sort (recursive, top-down). Stable: when two elements are
     * equivalent the one from the left half is copied first. Uses one
     * auxiliary array of the same length as the input.
     *
     * <p>Metrics: comparisons = comparator calls during merging,
     * copies = writes into the auxiliary array plus writes back into the
     * input, shifts = 0, swaps = 0, maximumDepth = deepest recursive call
     * (the first call is depth 1).</p>
     *
     * @param values     the array to sort (it is modified); must not be null
     * @param comparator the ordering rule; must not be null
     * @param <E>        element type
     * @return the operation counts
     * @throws NullPointerException if values or comparator is null
     */
    public static <E> SortMetrics mergeSort(
            E[] values,
            Comparator<? super E> comparator)
    {
        Objects.requireNonNull(values, "values must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        Object[] auxiliary = new Object[values.length];
        MutableSortMetrics metrics = new MutableSortMetrics();

        mergeSort(values, auxiliary, comparator,
                  0, values.length - 1, 1, metrics);

        return metrics.toRecord();
    }

    private static <E> void mergeSort(
            E[] values,
            Object[] auxiliary,
            Comparator<? super E> comparator,
            int left,
            int right,
            int depth,
            MutableSortMetrics metrics)
    {
        metrics.maximumDepth = Math.max(metrics.maximumDepth, depth);

        if (left >= right)
        {
            return;
        }

        int mid = left + (right - left) / 2;

        mergeSort(values, auxiliary, comparator,
                  left, mid, depth + 1, metrics);
        mergeSort(values, auxiliary, comparator,
                  mid + 1, right, depth + 1, metrics);
        merge(values, auxiliary, comparator,
              left, mid, right, metrics);
    }

    @SuppressWarnings("unchecked")
    private static <E> void merge(
            E[] values,
            Object[] auxiliary,
            Comparator<? super E> comparator,
            int left,
            int mid,
            int right,
            MutableSortMetrics metrics)
    {
        for (int i = left; i <= right; i++)
        {
            auxiliary[i] = values[i];
            metrics.copies++;
        }

        int leftIndex = left;
        int rightIndex = mid + 1;
        int destination = left;

        while (leftIndex <= mid && rightIndex <= right)
        {
            E leftValue = (E) auxiliary[leftIndex];
            E rightValue = (E) auxiliary[rightIndex];

            metrics.comparisons++;

            // <= 0 means the LEFT element wins ties, which keeps the sort stable.
            if (comparator.compare(leftValue, rightValue) <= 0)
            {
                values[destination] = leftValue;
                leftIndex++;
            }
            else
            {
                values[destination] = rightValue;
                rightIndex++;
            }

            metrics.copies++;
            destination++;
        }

        while (leftIndex <= mid)
        {
            values[destination] = (E) auxiliary[leftIndex];
            metrics.copies++;
            leftIndex++;
            destination++;
        }

        while (rightIndex <= right)
        {
            values[destination] = (E) auxiliary[rightIndex];
            metrics.copies++;
            rightIndex++;
            destination++;
        }
    }

    // ------------------------------------------------------------------
    // Quicksort
    // ------------------------------------------------------------------

    /**
     * Quicksort (recursive, Lomuto partitioning).
     *
     * <p>PIVOT STRATEGY: the last element of the current range is always
     * the pivot. This is simple, but sorted, reverse-sorted and all-equal
     * input produce one-sided partitions (worst case Θ(n²) time and
     * recursion depth about n). The pivot is excluded from both recursive
     * ranges. Not stable.</p>
     *
     * <p>Metrics: comparisons = comparator calls during partitioning,
     * swaps = element exchanges, shifts = 0, copies = 0,
     * maximumDepth = deepest recursive call (the first call is depth 1).</p>
     *
     * @param values     the array to sort in place; must not be null
     * @param comparator the ordering rule; must not be null
     * @param <E>        element type
     * @return the operation counts
     * @throws NullPointerException if values or comparator is null
     */
    public static <E> SortMetrics quickSort(
            E[] values,
            Comparator<? super E> comparator)
    {
        Objects.requireNonNull(values, "values must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        MutableSortMetrics metrics = new MutableSortMetrics();

        quickSort(values, comparator, 0, values.length - 1, 1, metrics);

        return metrics.toRecord();
    }

    private static <E> void quickSort(
            E[] values,
            Comparator<? super E> comparator,
            int low,
            int high,
            int depth,
            MutableSortMetrics metrics)
    {
        metrics.maximumDepth = Math.max(metrics.maximumDepth, depth);

        if (low >= high)
        {
            return;
        }

        int pivotIndex = partition(values, comparator, low, high, metrics);

        quickSort(values, comparator, low, pivotIndex - 1, depth + 1, metrics);
        quickSort(values, comparator, pivotIndex + 1, high, depth + 1, metrics);
    }

    private static <E> int partition(
            E[] values,
            Comparator<? super E> comparator,
            int low,
            int high,
            MutableSortMetrics metrics)
    {
        E pivot = values[high];
        int smallerEnd = low - 1;

        for (int current = low; current < high; current++)
        {
            metrics.comparisons++;

            if (comparator.compare(values[current], pivot) <= 0)
            {
                smallerEnd++;

                if (smallerEnd != current)
                {
                    swap(values, smallerEnd, current);
                    metrics.swaps++;
                }
            }
        }

        int pivotIndex = smallerEnd + 1;

        if (pivotIndex != high)
        {
            swap(values, pivotIndex, high);
            metrics.swaps++;
        }

        return pivotIndex;
    }

    private static <E> void swap(E[] values, int first, int second)
    {
        E temporary = values[first];
        values[first] = values[second];
        values[second] = temporary;
    }

    // ------------------------------------------------------------------
    // Internal helper
    // ------------------------------------------------------------------

    /** Mutable counters used while a sort runs; converted to a record at the end. */
    private static final class MutableSortMetrics
    {
        private long comparisons;
        private long swaps;
        private long shifts;
        private long copies;
        private int maximumDepth;

        private SortMetrics toRecord()
        {
            return new SortMetrics(
                comparisons, swaps, shifts, copies, maximumDepth);
        }
    }
}
