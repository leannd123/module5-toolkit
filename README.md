# Module 5: Search and Sort Toolkit with Dataset Analysis

**Author:** LeAnn Johnson  
**Java version:** 21  
**Tools:** BlueJ 6.0.0, Java 21, JUnit 5

## Purpose

This project is a small toolkit of searching and sorting algorithms that work on any object type through a `Comparator`, plus an experiment that measures how the algorithms behave on different kinds of data. It uses a `Product` record (ID, name, price, quantity) as the sample data.

The toolkit includes:

- Linear search and binary search
- Insertion sort, merge sort and quicksort
- A dataset generator for five input distributions
- A driver that runs a demo and the experiments and writes raw results to CSV files

## Project Layout

```
src/main/java/   Application source files
src/test/java/   JUnit 5 test files
docs/            Performance results, testing evidence and analysis
README.md        Project overview and instructions
AI_USE.md        AI assistance disclosure
```

| File | Role |
|---|---|
| `Product` | Record with validation (ID > 0, non-blank name, price >= 0, quantity >= 0) |
| `ProductOrderings` | The four required comparators |
| `SearchAlgorithms` | Generic `linearSearch` and `binarySearch` |
| `SortingAlgorithms` | Generic `insertionSort`, `mergeSort` and `quickSort` |
| `SearchMetrics` | Record: `index`, `comparisons` |
| `SortMetrics` | Record: `comparisons`, `swaps`, `shifts`, `copies`, `maximumDepth` |
| `DatasetFactory` | Creates reproducible product arrays for each distribution |
| `AnalysisDriver` | Workflow demo, search experiment and sort experiment |

The core algorithm classes never print anything. Only `AnalysisDriver` prints.

## How to Compile and Run

**In BlueJ (what I used):**

1. Open the project folder in BlueJ (**Project > Open Non BlueJ...** if needed).
2. Click **Compile**. All classes should lose their striped pattern.
3. Right-click `AnalysisDriver` and choose `void main(String[] args)`.

**From a terminal (Java 21), starting in the repository root:**

```bash
cd src/main/java
javac *.java
java AnalysisDriver
```

Running `AnalysisDriver` prints the workflow demo, the search results and a sort summary table. It also writes `search_results.csv` and `sort_results.csv` to the folder it is run from.

## How to Run the Tests

For the downloaded repository, place copies of the Java source files and JUnit test files in the same BlueJ project folder before compiling and running the tests.

In BlueJ, click **Run Tests** in the left panel. There are 12 JUnit 5 tests:

| File | Tests |
|---|---:|
| `ProductTest` | 1 |
| `SearchAlgorithmsTest` | 4 |
| `SortingAlgorithmsTest` | 7 |
| **Total** | **12** |

The tests cover empty and single-element arrays, sorted, reverse-sorted, random and duplicate-heavy input, all four comparators, a descending comparator, found and missing search targets, duplicate matches, stability of insertion sort and merge sort, and null arguments. `Arrays.sort` is used only inside the tests as a reference answer.

All 12 JUnit tests passed successfully in BlueJ with zero errors and zero failures. The combined test suite completed in 169 milliseconds.

## Comparators

All four comparators use product ID as either the primary ordering key or the final tie-breaker, so each ordering is a total order on products with unique IDs.

| Comparator | Definition |
|---|---|
| `BY_ID` | Product ID, ascending |
| `BY_NAME_THEN_ID` | Name ascending, ignoring upper/lower case (`String.CASE_INSENSITIVE_ORDER`), then ID |
| `BY_PRICE_THEN_ID` | Price ascending, then ID |
| `BY_QUANTITY_THEN_ID` | Quantity ascending, then ID |

**Experiment comparator:** The sort experiment orders by quantity only, with no ID tie-breaker. The four required comparators distinguish products with unique IDs, so they would not produce equivalent comparison keys for distinct products. Using quantity alone lets products with the same quantity compare as equal.

## Algorithms and Contracts

- **Binary search** requires the array to be sorted by the same comparator that is passed to the search. The order may be ascending or descending, as long as the array was sorted with that comparator. If multiple elements compare as equal to the target, binary search may return any matching index.
- **Linear search** returns the first matching index. Both searches return `-1` when the target is not found.
- **Insertion sort** and **merge sort** are stable. **Quicksort** is not.
- **Merge sort** uses one auxiliary array of the same length as the input, requiring extra storage proportional to n.
- All sorts modify the array they are given and return a `SortMetrics`.
- A null array or null comparator throws `NullPointerException`.

## Pivot Strategy

Quicksort uses Lomuto partitioning and always picks the last element of the current range as the pivot. The pivot is left out of both recursive calls. This is simple, but sorted, reverse-sorted and all-equal input can split the array very unevenly, resulting in quadratic time and recursion depth close to n.

## Experiment Design

- **Sizes:** 100, 500, 1,000 and 5,000
- **Distributions:** Sorted, reverse sorted, random, nearly sorted and duplicate-heavy
- **Trials:** 3 per condition
- **Seed:** 223 for reproducible datasets
- **Fair comparison:** One source dataset is created per condition and cloned before every trial, so each algorithm starts from identical input.
- **Timing:** `System.nanoTime()` measures the sort call only. Dataset creation, verification and printing are outside the timed region. Each algorithm runs three warm-up rounds first.
- **Verification:** Every result is checked to be in order before it is recorded. The driver throws an exception if it is not.

### Dataset Construction

| Distribution | Description |
|---|---|
| Random | Shuffled unique IDs, quantity in a wide range |
| Duplicate-heavy | Same as random but quantity is only 0 to 9 |
| Sorted | Random data sorted by the experiment comparator |
| Reverse sorted | The sorted data in the opposite order |
| Nearly sorted | Sorted data followed by `size / 20` random swap attempts for the tested sizes. This is about 5% as many attempts as elements, not exactly 5% of positions changed. |

### CSV Results

**`sort_results.csv` columns:**

`algorithm, inputSize, distribution, trial, comparisons, swaps, shifts, copies, maximumDepth, elapsedNanoseconds`

**`search_results.csv` columns:**

`algorithm, inputSize, target, index, comparisons`

The targets are the first, middle and last element and one missing ID, searched in data sorted by ID.

## Testing and Performance Evidence

- [Compilation evidence](docs/Compilation.png)
- [Combined JUnit test results](docs/AllTestResults.png)
- [Product test results](docs/ProductTestResults.png)
- [Search test results](docs/SearchTestResults.png)
- [Sorting test results](docs/SortingTestResults.png)
- [Console output](docs/console_output.txt)
- [Search experiment results](docs/search_results.csv)
- [Sorting experiment results](docs/sort_results.csv)
- [Written performance analysis](docs/Analysis.md)

## Known Limitations

- **Recursion depth:** Quicksort on sorted or reverse-sorted input can recurse about n levels deep. At the largest experiment size of 5,000 elements, it reached a depth of 5,000 and completed successfully. Much larger sorted inputs could overflow the default Java stack.
- **Timings are noisy:** Elapsed time depends on the computer, the JIT compiler and what else is running, so the comparison and movement counts are more reliable than the times. Three trials is a small sample.
- **Limited dataset sizes:** Only four sizes were tested, with a maximum of 5,000 elements, following the suggested experiment sizes in the assignment. The results show trends, not exact behavior for much larger data.
- **Name ordering ignores case:** "apple" and "Apple" compare as equal on name and are separated by ID.
- **Binary search with duplicate keys:** Binary search may return any matching position.
- **Move counts are not directly comparable across algorithms:** Insertion sort counts shifts, quicksort counts swaps, and merge sort counts copies. The summary table adds them together as "moves" for a rough comparison.
- **Product data is generated:** The products are not real inventory records. Prices and quantities are randomly generated.

## Use of AI

See [AI_USE.md](AI_USE.md) for how I used AI assistance on this project.
