import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;

/**
 * Demonstrates the toolkit and runs the dataset experiments.
 *
 * <p>Run main to:</p>
 * <ol>
 *   <li>show the sort-then-search workflow on a product dataset,</li>
 *   <li>compare linear and binary search comparison counts
 *       (writes search_results.csv),</li>
 *   <li>compare insertion sort, merge sort and quicksort
 *       (writes sort_results.csv).</li>
 * </ol>
 *
 * <p>The CSV files are written to the folder the program is run from
 * (the BlueJ project folder).</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class AnalysisDriver
{
    /**
     * Ordering used in the sort experiment. It compares quantity only (no ID
     * tie-breaker) so that products with the same quantity are equivalent.
     * Without this, the duplicate-heavy data would contain no ties.
     */
    private static final Comparator<Product> EXPERIMENT_ORDER =
        Comparator.comparingInt(Product::quantity);

    private static final int[] SIZES = {100, 500, 1_000, 5_000};
    private static final int TRIALS = 3;
    private static final long SEED = 223L;

    private interface Sorter
    {
        SortMetrics sort(Product[] values, Comparator<Product> comparator);
    }

    private record Algorithm(String name, Sorter sorter)
    {
    }

    private AnalysisDriver()
    {
    }

    public static void main(String[] args) throws IOException
    {
        runWorkflowDemo();
        runSearchExperiment();
        runSortExperiment();
    }

    // ------------------------------------------------------------------
    // 1. Workflow demonstration
    // ------------------------------------------------------------------

    private static void runWorkflowDemo()
    {
        System.out.println("=== Workflow demonstration ===");

        Product[] products = DatasetFactory.create(
            DatasetFactory.Distribution.RANDOM, 1_000, SEED,
            ProductOrderings.BY_ID);

        SortMetrics sort = SortingAlgorithms.mergeSort(
            products, ProductOrderings.BY_ID);
        System.out.println("Sorted 1000 products by ID with merge sort: "
            + sort);

        showSearch(products, 437);
        showSearch(products, 2_000);
        System.out.println();
    }

    private static void showSearch(Product[] sortedById, int productId)
    {
        Product target = new Product(productId, "Target", 0.0, 0);

        SearchMetrics linear = SearchAlgorithms.linearSearch(
            sortedById, target, ProductOrderings.BY_ID);
        SearchMetrics binary = SearchAlgorithms.binarySearch(
            sortedById, target, ProductOrderings.BY_ID);

        System.out.println("Search for ID " + productId + ":");
        System.out.println("  linear: " + linear);
        System.out.println("  binary: " + binary);

        if (binary.index() >= 0)
        {
            System.out.println("  found: " + sortedById[binary.index()]);
        }
        else
        {
            System.out.println("  not found");
        }
    }

    // ------------------------------------------------------------------
    // 2. Search experiment
    // ------------------------------------------------------------------

    private static void runSearchExperiment() throws IOException
    {
        System.out.println("=== Search experiment (comparison counts) ===");
        System.out.println("algorithm,inputSize,target,index,comparisons");

        try (PrintWriter out = new PrintWriter(
                new FileWriter("search_results.csv")))
        {
            out.println("algorithm,inputSize,target,index,comparisons");

            for (int size : SIZES)
            {
                Product[] products = DatasetFactory.create(
                    DatasetFactory.Distribution.RANDOM, size, SEED,
                    ProductOrderings.BY_ID);
                SortingAlgorithms.mergeSort(products, ProductOrderings.BY_ID);

                String[] labels = {"first", "middle", "last", "missing"};
                int[] ids = {
                    products[0].productId(),
                    products[size / 2].productId(),
                    products[size - 1].productId(),
                    size + 1                       // IDs are 1..size, so absent
                };

                for (int t = 0; t < labels.length; t++)
                {
                    Product target = new Product(ids[t], "Target", 0.0, 0);

                    record(out, "linear", size, labels[t],
                        SearchAlgorithms.linearSearch(
                            products, target, ProductOrderings.BY_ID));
                    record(out, "binary", size, labels[t],
                        SearchAlgorithms.binarySearch(
                            products, target, ProductOrderings.BY_ID));
                }
            }
        }

        System.out.println();
    }

    private static void record(
            PrintWriter out, String algorithm, int size,
            String label, SearchMetrics result)
    {
        String row = algorithm + "," + size + "," + label + ","
            + result.index() + "," + result.comparisons();

        out.println(row);
        System.out.println(row);
    }

    // ------------------------------------------------------------------
    // 3. Sort experiment
    // ------------------------------------------------------------------

    private static void runSortExperiment() throws IOException
    {
        List<Algorithm> algorithms = List.of(
            new Algorithm("insertion", SortingAlgorithms::insertionSort),
            new Algorithm("merge", SortingAlgorithms::mergeSort),
            new Algorithm("quick", SortingAlgorithms::quickSort));

        warmUp(algorithms);

        System.out.println("=== Sort experiment (averages over "
            + TRIALS + " trials) ===");
        System.out.printf("%-10s %-16s %6s %14s %14s %12s %6s%n",
            "algorithm", "distribution", "size", "avgComparisons",
            "avgMoves", "avgMs", "depth");

        try (PrintWriter out = new PrintWriter(
                new FileWriter("sort_results.csv")))
        {
            out.println("algorithm,inputSize,distribution,trial,comparisons,"
                + "swaps,shifts,copies,maximumDepth,elapsedNanoseconds");

            for (DatasetFactory.Distribution distribution
                    : DatasetFactory.Distribution.values())
            {
                for (int size : SIZES)
                {
                    // One source dataset per condition.
                    Product[] source = DatasetFactory.create(
                        distribution, size, SEED, EXPERIMENT_ORDER);

                    for (Algorithm algorithm : algorithms)
                    {
                        runCondition(out, algorithm, distribution, size, source);
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Raw results saved to sort_results.csv and "
            + "search_results.csv");
    }

    private static void runCondition(
            PrintWriter out,
            Algorithm algorithm,
            DatasetFactory.Distribution distribution,
            int size,
            Product[] source)
    {
        long totalComparisons = 0;
        long totalMoves = 0;
        long totalNanoseconds = 0;
        int maximumDepth = 0;

        for (int trial = 1; trial <= TRIALS; trial++)
        {
            Product[] values = source.clone();     // fresh copy every trial

            long start = System.nanoTime();
            SortMetrics metrics = algorithm.sorter().sort(
                values, EXPERIMENT_ORDER);
            long elapsed = System.nanoTime() - start;

            verifySorted(values, size);            // outside the timed region

            out.println(algorithm.name() + "," + size + "," + distribution
                + "," + trial + "," + metrics.comparisons()
                + "," + metrics.swaps() + "," + metrics.shifts()
                + "," + metrics.copies() + "," + metrics.maximumDepth()
                + "," + elapsed);

            totalComparisons += metrics.comparisons();
            totalMoves += metrics.swaps() + metrics.shifts() + metrics.copies();
            totalNanoseconds += elapsed;
            maximumDepth = Math.max(maximumDepth, metrics.maximumDepth());
        }

        System.out.printf("%-10s %-16s %6d %14d %14d %12.3f %6d%n",
            algorithm.name(), distribution, size,
            totalComparisons / TRIALS,
            totalMoves / TRIALS,
            totalNanoseconds / (double) TRIALS / 1_000_000.0,
            maximumDepth);
    }

    /** Runs each sort a few times first so start-up cost is not measured. */
    private static void warmUp(List<Algorithm> algorithms)
    {
        Product[] source = DatasetFactory.create(
            DatasetFactory.Distribution.RANDOM, 1_000, SEED, EXPERIMENT_ORDER);

        for (int round = 0; round < 3; round++)
        {
            for (Algorithm algorithm : algorithms)
            {
                algorithm.sorter().sort(source.clone(), EXPERIMENT_ORDER);
            }
        }
    }

    private static void verifySorted(Product[] values, int expectedSize)
    {
        if (values.length != expectedSize)
        {
            throw new IllegalStateException("array length changed");
        }

        for (int i = 0; i < values.length - 1; i++)
        {
            if (EXPERIMENT_ORDER.compare(values[i], values[i + 1]) > 0)
            {
                throw new IllegalStateException("array is not sorted");
            }
        }
    }
}
