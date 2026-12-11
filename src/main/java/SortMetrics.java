/**
 * Operation counts collected during one sort.
 *
 * @param comparisons  comparator calls
 * @param swaps        element exchanges (quicksort)
 * @param shifts       one-position moves (insertion sort)
 * @param copies       writes into or out of the auxiliary array (merge sort)
 * @param maximumDepth deepest recursion level reached (1 when not recursive)
 */
public record SortMetrics(
        long comparisons,
        long swaps,
        long shifts,
        long copies,
        int maximumDepth)
{
}
