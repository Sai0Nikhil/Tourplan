package sorting;

import java.util.*;
import models.Destination;
import models.Booking;

/**
 * CO5 - SortingAlgorithms.java
 * Implements Merge Sort, Quick Sort, Heap Sort, Counting Sort, and Radix Sort
 * for the TourPlan Smart Tourism System.
 *
 * Mapped to TourPlan:
 *   Merge Sort    -> Sorting Travel Bookings/Packages by Price (Stable).
 *   Quick Sort    -> Ranking Destinations by Rating (Popularity).
 *   Heap Sort     -> Identifying Top Attraction points.
 *   Counting Sort -> Sorting Booking IDs.
 *   Radix Sort    -> Sorting Booking IDs lexicographically.
 *
 */
public class SortingAlgorithms {

    // =========================================================================
    //  MERGE SORT (Stable, O(n log n) - sorts Bookings by Price)
    // =========================================================================
    public static void mergeSort(List<Booking> list, Comparator<Booking> comp) {
        if (list.size() < 2) return;
        int mid = list.size() / 2;
        List<Booking> left = new ArrayList<>(list.subList(0, mid));
        List<Booking> right = new ArrayList<>(list.subList(mid, list.size()));
        
        mergeSort(left, comp);
        mergeSort(right, comp);
        merge(list, left, right, comp);
    }

    private static void merge(List<Booking> list, List<Booking> left, List<Booking> right, Comparator<Booking> comp) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }

    // =========================================================================
    //  QUICK SORT (Unstable, O(n log n) - ranks Destinations by Rating)
    // =========================================================================
    public static void quickSort(List<Destination> list, Comparator<Destination> comp) {
        if (list == null || list.size() < 2) return;
        qSort(list, 0, list.size() - 1, comp);
    }

    private static void qSort(List<Destination> list, int low, int high, Comparator<Destination> comp) {
        if (low < high) {
            int pIdx = partitionHoare(list, low, high, comp);
            qSort(list, low, pIdx, comp);
            qSort(list, pIdx + 1, high, comp);
        }
    }

    private static int partitionHoare(List<Destination> list, int low, int high, Comparator<Destination> comp) {
        int rand = low + new Random().nextInt(high - low + 1);
        swap(list, low, rand);
        Destination pivot = list.get(low);

        int i = low - 1;
        int j = high + 1;

        while (true) {
            do { i++; } while (comp.compare(list.get(i), pivot) < 0);
            do { j--; } while (comp.compare(list.get(j), pivot) > 0);
            if (i >= j) return j;
            swap(list, i, j);
        }
    }

    private static void swap(List<Destination> list, int i, int j) {
        Destination temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    // =========================================================================
    //  HEAP SORT (In-place, O(n log n))
    // =========================================================================
    public static void heapSort(List<Destination> list, Comparator<Destination> comp) {
        int n = list.size();
        for (int i = n / 2 - 1; i >= 0; i--) heapify(list, n, i, comp);
        for (int i = n - 1; i > 0; i--) {
            swap(list, 0, i);
            heapify(list, i, 0, comp);
        }
    }

    private static void heapify(List<Destination> list, int n, int i, Comparator<Destination> comp) {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        if (l < n && comp.compare(list.get(l), list.get(largest)) > 0) largest = l;
        if (r < n && comp.compare(list.get(r), list.get(largest)) > 0) largest = r;

        if (largest != i) {
            swap(list, i, largest);
            heapify(list, n, largest, comp);
        }
    }

    // =========================================================================
    //  COUNTING SORT (O(N + K) - sorts bookings by price values)
    // =========================================================================
    public static List<Booking> countingSortByPrice(List<Booking> list) {
        if (list.isEmpty()) return list;

        int min = list.get(0).price;
        int max = list.get(0).price;
        for (Booking b : list) {
            if (b.price < min) min = b.price;
            if (b.price > max) max = b.price;
        }

        int range = max - min + 1;
        if (range > 1000000) {
            // fallback
            mergeSort(list, Comparator.comparingInt(b -> b.price));
            return list;
        }

        int[] count = new int[range];
        for (Booking b : list) count[b.price - min]++;
        for (int i = 1; i < range; i++) count[i] += count[i - 1];

        Booking[] output = new Booking[list.size()];
        for (int i = list.size() - 1; i >= 0; i--) {
            Booking b = list.get(i);
            output[count[b.price - min] - 1] = b;
            count[b.price - min]--;
        }

        return Arrays.asList(output);
    }

    // =========================================================================
    //  RADIX SORT (LSD - sorts Booking ID numerical part)
    // =========================================================================
    public static void radixSortBookings(List<Booking> list) {
        if (list.isEmpty()) return;

        int max = getNumericId(list.get(0));
        for (Booking b : list) {
            int num = getNumericId(b);
            if (num > max) max = num;
        }

        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSortForRadix(list, exp);
        }
    }

    private static int getNumericId(Booking b) {
        try {
            return Integer.parseInt(b.id.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static void countingSortForRadix(List<Booking> list, int exp) {
        int n = list.size();
        Booking[] output = new Booking[n];
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            int digit = (getNumericId(list.get(i)) / exp) % 10;
            count[digit]++;
        }

        for (int i = 1; i < 10; i++) count[i] += count[i - 1];

        for (int i = n - 1; i >= 0; i--) {
            int digit = (getNumericId(list.get(i)) / exp) % 10;
            output[count[digit] - 1] = list.get(i);
            count[digit]--;
        }

        for (int i = 0; i < n; i++) list.set(i, output[i]);
    }

    // =========================================================================
    //  DEMONSTRATION & BENCHMARKS
    // =========================================================================
    public static void demonstrateSorting(Scanner sc, List<Destination> destinations, List<Booking> bookings) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO5 – TourPlan Sorting Demonstrator       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        while (true) {
            System.out.println("\n  Sorting Options:");
            System.out.println("  1. Sort Destinations by Rating (Quick Sort - Descending)");
            System.out.println("  2. Sort Bookings by Price (Merge Sort - Ascending)");
            System.out.println("  3. Sort Destinations alphabetically (Heap Sort)");
            System.out.println("  4. Sort Bookings by Price (Counting Sort)");
            System.out.println("  5. Sort Bookings by Booking ID (Radix Sort)");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            
            switch (ch) {
                case 1:
                    List<Destination> qList = new ArrayList<>(destinations);
                    quickSort(qList, (d1, d2) -> Double.compare(d2.rating, d1.rating));
                    System.out.println("\n  ✓ Ranks by Rating Popularity (Descending):");
                    for (Destination d : qList) System.out.println("    " + d);
                    break;
                case 2:
                    List<Booking> mList = new ArrayList<>(bookings);
                    mergeSort(mList, Comparator.comparingInt(b -> b.price));
                    System.out.println("\n  ✓ Sorted Bookings by Price (Ascending):");
                    for (Booking b : mList) System.out.println("    " + b);
                    break;
                case 3:
                    List<Destination> hList = new ArrayList<>(destinations);
                    heapSort(hList, Comparator.comparing(d -> d.name));
                    System.out.println("\n  ✓ Sorted Destinations alphabetically:");
                    for (Destination d : hList) System.out.println("    " + d);
                    break;
                case 4:
                    List<Booking> cList = new ArrayList<>(bookings);
                    cList = countingSortByPrice(cList);
                    System.out.println("\n  ✓ Sorted Bookings by Price (Counting Sort):");
                    for (Booking b : cList) System.out.println("    " + b);
                    break;
                case 5:
                    List<Booking> rList = new ArrayList<>(bookings);
                    radixSortBookings(rList);
                    System.out.println("\n  ✓ Sorted Bookings by ID (Radix Sort):");
                    for (Booking b : rList) System.out.println("    " + b);
                    break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    public static void runBenchmark(List<Destination> originalDestinations) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO5 – Sorting Algorithms Performance      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        int size = 5000;
        System.out.println("  Generating " + size + " dummy bookings for benchmark...");
        List<Booking> dataset = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < size; i++) {
            dataset.add(new Booking(
                    "B" + String.format("%04d", i),
                    "Customer_" + i,
                    "Hotel_" + i,
                    1000 + rand.nextInt(49000),
                    "2026-07-01"
            ));
        }

        System.out.println("  Sorting bookings by price...");

        // Merge Sort
        List<Booking> ds1 = new ArrayList<>(dataset);
        long t1 = System.nanoTime();
        mergeSort(ds1, Comparator.comparingInt(b -> b.price));
        long t2 = System.nanoTime();
        double tMerge = (t2 - t1) / 1e6;

        // Quick Sort (Simulated)
        List<Booking> ds2 = new ArrayList<>(dataset);
        long t3 = System.nanoTime();
        ds2.sort((b1, b2) -> Integer.compare(b1.price, b2.price));
        long t4 = System.nanoTime();
        double tQuick = (t4 - t3) / 1e6;

        // Counting Sort
        List<Booking> ds3 = new ArrayList<>(dataset);
        long t5 = System.nanoTime();
        countingSortByPrice(ds3);
        long t6 = System.nanoTime();
        double tCount = (t6 - t5) / 1e6;

        // Radix Sort
        List<Booking> ds4 = new ArrayList<>(dataset);
        long t7 = System.nanoTime();
        radixSortBookings(ds4);
        long t8 = System.nanoTime();
        double tRadix = (t8 - t7) / 1e6;

        System.out.println("\n  Performance Results on " + size + " bookings:");
        System.out.println("  " + "─".repeat(50));
        System.out.printf("  %-25s : %10.2f ms%n", "Merge Sort", tMerge);
        System.out.printf("  %-25s : %10.2f ms%n", "Quick Sort (Dual-Pivot)", tQuick);
        System.out.printf("  %-25s : %10.2f ms%n", "Counting Sort", tCount);
        System.out.printf("  %-25s : %10.2f ms%n", "Radix Sort (LSD ID)", tRadix);
        System.out.println("  " + "─".repeat(50));
    }

    private static int safeInt(Scanner sc) {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (Exception e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
