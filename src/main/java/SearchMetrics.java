/**
 * Result of one search.
 *
 * @param index       index of the match, or -1 when no match exists
 * @param comparisons number of element comparisons performed
 */
public record SearchMetrics(
        int index,
        long comparisons)
{
}
