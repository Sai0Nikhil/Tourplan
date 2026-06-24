package algorithms;

import java.util.*;
import models.Destination;
import models.Activity;

/**
 * CO6 - GreedyDP.java
 * Implements Greedy algorithms (Activity Selection, Fractional Knapsack, Huffman, Coin Change)
 * and Dynamic Programming algorithms (0/1 Knapsack, LCS, LIS, Edit Distance, Matrix Chain)
 * for the TourPlan Smart Tourism System.
 *
 */
public class GreedyDP {

    // =========================================================================
    //  GREEDY 1: ACTIVITY SELECTION (Daily Travel Sightseeing Itinerary)
    // =========================================================================
    public static void demonstrateActivitySelection(Scanner sc, List<Activity> activities) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║  CO6 – Greedy Activity Selection (Sightseeing)   ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        if (activities.isEmpty()) {
            System.out.println("  No activities loaded.");
            return;
        }

        List<Activity> sorted = new ArrayList<>(activities);
        sorted.sort(Comparator.comparingInt(a -> a.endTime));

        List<Activity> selected = new ArrayList<>();
        selected.add(sorted.get(0));
        int lastEndTime = sorted.get(0).endTime;

        for (int i = 1; i < sorted.size(); i++) {
            Activity curr = sorted.get(i);
            if (curr.startTime >= lastEndTime) {
                selected.add(curr);
                lastEndTime = curr.endTime;
            }
        }

        System.out.println("\n  Available Activity Slots (Sorted by End Time):");
        for (Activity a : sorted) {
            System.out.printf("    %-5s: Dest %-5s | %-25s | Cost: Rs.%,d | %02d:00 - %02d:00%n",
                    a.id, a.destinationId, a.name, a.cost, a.startTime, a.endTime);
        }

        System.out.println("\n  ✓ Maximized Schedule of Non-overlapping Activities (" + selected.size() + "):");
        System.out.println("  " + "─".repeat(70));
        for (Activity a : selected) {
            System.out.printf("    ➔ [%-5s] %-25s | Cost: Rs.%,d | Slot: %02d:00 - %02d:00%n",
                    a.id, a.name, a.cost, a.startTime, a.endTime);
        }
        System.out.println("  " + "─".repeat(70));
    }

    // =========================================================================
    //  GREEDY 2: FRACTIONAL KNAPSACK (Optimizing Itinerary Attraction Points)
    // =========================================================================
    static class TourPackItem {
        String name;
        int value; // tourist value
        int weight; // cost/time weight
        TourPackItem(String n, int v, int w) { this.name = n; this.value = v; this.weight = w; }
    }

    public static void demonstrateFractionalKnapsack(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║     CO6 – Fractional Knapsack (Tour Budget)      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        List<TourPackItem> items = new ArrayList<>();
        items.add(new TourPackItem("Premium City Tour Guide", 100, 20));
        items.add(new TourPackItem("Adventure Theme Park Entry", 120, 30));
        items.add(new TourPackItem("Historical Monuments Pass", 60, 10));
        items.add(new TourPackItem("Local Cuisine Dining Vouchers", 90, 15));

        System.out.println("  Available Tour Attractions/Upgrades:");
        for (TourPackItem item : items) {
            System.out.printf("    - %-30s | Value: %3d | Cost: Rs.%2d,000 | Ratio: %.2f%n",
                    item.name, item.value, item.weight, (double) item.value / item.weight);
        }

        System.out.print("\n  Enter Maximum Budget Limit (units of Rs.1,000, e.g. 40): ");
        int capacity = safeInt(sc);

        items.sort((i1, i2) -> Double.compare((double) i2.value / i2.weight, (double) i1.value / i1.weight));

        double totalValue = 0;
        int currentWeight = 0;

        System.out.println("\n  Optimal Selection:");
        System.out.println("  " + "─".repeat(75));

        for (TourPackItem s : items) {
            if (currentWeight + s.weight <= capacity) {
                currentWeight += s.weight;
                totalValue += s.value;
                System.out.printf("    [100%%] Included: %-30s | Cost: Rs.%2d,000 | Added Value: %3d%n", s.name, s.weight, s.value);
            } else {
                int remaining = capacity - currentWeight;
                double fraction = (double) remaining / s.weight;
                double addedVal = s.value * fraction;
                totalValue += addedVal;
                currentWeight += remaining;
                System.out.printf("    [%3.1f%%] Included: %-30s | Cost: Rs.%2d,000 | Added Value: %3.1f (Fractional)%n", 
                        fraction * 100, s.name, remaining, addedVal);
                break;
            }
        }
        System.out.println("  " + "─".repeat(75));
        System.out.printf("  ✓ Total Optimized Tourism Value: %.2f%n", totalValue);
    }

    // =========================================================================
    //  GREEDY 3: HUFFMAN CODING (Itinerary Compression)
    // =========================================================================
    static class HuffmanNode implements Comparable<HuffmanNode> {
        char ch;
        int freq;
        HuffmanNode left, right;
        HuffmanNode(char ch, int freq) { this.ch = ch; this.freq = freq; }
        HuffmanNode(int freq, HuffmanNode left, HuffmanNode right) {
            this.freq = freq; this.left = left; this.right = right;
        }
        @Override public int compareTo(HuffmanNode o) { return Integer.compare(this.freq, o.freq); }
    }

    public static void demonstrateHuffman(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO6 – Huffman Coding (Itinerary Compression)║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter itinerary details string: ");
        String text = sc.nextLine().trim();
        if (text.isEmpty()) text = "TOURPLAN_SIGHTSEEING_SCHEDULER";

        Map<Character, Integer> freqMap = new HashMap<>();
        for (char c : text.toCharArray()) freqMap.put(c, freqMap.getOrDefault(c, 0) + 1);

        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }

        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.add(new HuffmanNode(left.freq + right.freq, left, right));
        }

        HuffmanNode root = pq.poll();
        Map<Character, String> codes = new HashMap<>();
        generateHuffmanCodes(root, "", codes);

        System.out.println("\n  Huffman Prefix Codes Table:");
        System.out.println("  " + "─".repeat(30));
        for (Map.Entry<Character, String> entry : codes.entrySet()) {
            System.out.printf("    Character '%c' ➔ Code: %s%n", entry.getKey(), entry.getValue());
        }
        System.out.println("  " + "─".repeat(30));

        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) encoded.append(codes.get(c));

        int origBits = text.length() * 8;
        int compBits = encoded.length();
        double ratio = (double) compBits / origBits * 100;

        System.out.println("  Original Itinerary: " + text);
        System.out.println("  Encoded Binary     : " + encoded);
        System.out.println("  Original Size      : " + origBits + " bits");
        System.out.println("  Compressed Size    : " + compBits + " bits");
        System.out.printf("  ✓ Compression Ratio: %.2f%%%n", ratio);
    }

    private static void generateHuffmanCodes(HuffmanNode node, String code, Map<Character, String> codes) {
        if (node == null) return;
        if (node.left == null && node.right == null) {
            codes.put(node.ch, code);
            return;
        }
        generateHuffmanCodes(node.left, code + "0", codes);
        generateHuffmanCodes(node.right, code + "1", codes);
    }

    // =========================================================================
    //  GREEDY 4: COIN CHANGE (Travel Cash Denominations)
    // =========================================================================
    public static void demonstrateCoinChange(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║       CO6 – Greedy Coin Change (Travel Cash)     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        int[] notes = {2000, 500, 200, 100, 50, 20, 10, 5, 2, 1};
        System.out.println("  Standard Notes Available: " + Arrays.toString(notes));
        System.out.print("  Enter total travel cash required (Rs): ");
        int amount = safeInt(sc);

        int remaining = amount;
        Map<Integer, Integer> count = new LinkedHashMap<>();

        for (int note : notes) {
            if (remaining >= note) {
                int qty = remaining / note;
                count.put(note, qty);
                remaining %= note;
            }
        }

        System.out.println("\n  Optimal Distribution (Greedy approach):");
        System.out.println("  " + "─".repeat(45));
        int totalNotes = 0;
        for (Map.Entry<Integer, Integer> entry : count.entrySet()) {
            System.out.printf("    Rs.%-4d Notes : %d%n", entry.getKey(), entry.getValue());
            totalNotes += entry.getValue();
        }
        System.out.println("  " + "─".repeat(45));
        System.out.println("  ✓ Total Notes Used: " + totalNotes);
    }

    // =========================================================================
    //  DP 1: 0/1 KNAPSACK (Selecting Tour Package Combinations)
    // =========================================================================
    static class TourPackage {
        String name;
        int cost;
        int value;
        TourPackage(String n, int c, int v) { this.name = n; this.cost = c; this.value = v; }
    }

    public static void demonstrate01Knapsack(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO6 – DP 0/1 Knapsack (Tour Packages)       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        List<TourPackage> packages = new ArrayList<>();
        packages.add(new TourPackage("Heritage Temple Walk (D003)", 15, 80));
        packages.add(new TourPackage("Adventure Beach Surfing (D004)", 20, 100));
        packages.add(new TourPackage("Eiffel Tower Premium Access (D002)", 30, 140));
        packages.add(new TourPackage("Broadway Ticket Package (D005)", 10, 50));

        System.out.println("  Available Tour Packages:");
        for (int i = 0; i < packages.size(); i++) {
            TourPackage c = packages.get(i);
            System.out.printf("    %d. %-35s | Cost (Days): %2d | Value: %3d%n",
                    i + 1, c.name, c.cost, c.value);
        }

        System.out.print("\n  Enter Maximum Days Available for Trip: ");
        int maxW = safeInt(sc);

        int N = packages.size();
        int[][] dp = new int[N + 1][maxW + 1];

        for (int i = 1; i <= N; i++) {
            TourPackage pack = packages.get(i - 1);
            for (int w = 0; w <= maxW; w++) {
                if (pack.cost <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - pack.cost] + pack.value);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        List<TourPackage> selected = new ArrayList<>();
        int w = maxW;
        for (int i = N; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                TourPackage pack = packages.get(i - 1);
                selected.add(pack);
                w -= pack.cost;
            }
        }

        System.out.println("\n  ✓ Best Combination Selected:");
        System.out.println("  " + "─".repeat(70));
        for (TourPackage c : selected) {
            System.out.printf("    ➔ %-38s | Cost: %2d days | Value: %3d%n", c.name, c.cost, c.value);
        }
        System.out.println("  " + "─".repeat(70));
        System.out.println("  ✓ Total Optimized Value achieved: " + dp[N][maxW]);
    }

    // =========================================================================
    //  DP 2: LCS (Longest Common Subsequence of Itinerary Destinations)
    // =========================================================================
    public static void demonstrateLCS(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO6 – Longest Common Subsequence (Itinerary)║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Itinerary String A (cities): ");
        String a = sc.nextLine().trim();
        System.out.print("  Enter Itinerary String B (cities): ");
        String b = sc.nextLine().trim();

        if (a.isEmpty()) a = "Bangalore,Paris,London,Rome";
        if (b.isEmpty()) b = "Paris,London,Rome,Cairo";

        int m = a.length();
        int n = b.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1] + 1;
                else dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }

        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                sb.append(a.charAt(i - 1));
                i--; j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) i--;
            else j--;
        }
        String lcs = sb.reverse().toString();

        System.out.println("\n  DP LCS Matrix computed.");
        System.out.println("  LCS Length (matching chars): " + dp[m][n]);
        System.out.println("  LCS String: \"" + lcs + "\"");
    }

    // =========================================================================
    //  DP 3: LIS (Longest Increasing Subsequence - Tourism Visitor Growth)
    // =========================================================================
    public static void demonstrateLIS(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO6 – Longest Increasing Subsequence (LIS)  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        int[] visitors = {15000, 18000, 16000, 22000, 20000, 30000, 25000, 35000};
        System.out.println("  Tourism Seasonal Visitor Statistics: " + Arrays.toString(visitors));

        int n = visitors.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (visitors[i] > visitors[j]) dp[i] = Math.max(dp[i], dp[j] + 1);
            }
        }

        int lis = 0;
        for (int val : dp) if (val > lis) lis = val;

        System.out.println("\n  LIS Length (Continuous seasonal growth periods): " + lis);
    }

    // =========================================================================
    //  DP 4: EDIT DISTANCE (Fuzzy Destination Name Matching)
    // =========================================================================
    public static void demonstrateEditDistance(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║    CO6 – Edit Distance (Fuzzy Destination search)║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Search Term A: "); String s1 = sc.nextLine().trim();
        System.out.print("  Enter Search Term B: "); String s2 = sc.nextLine().trim();

        if (s1.isEmpty()) s1 = "Banglore";
        if (s2.isEmpty()) s2 = "Bangalore";

        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
            }
        }

        System.out.println("\n  Edit Distance between \"" + s1 + "\" and \"" + s2 + "\" is: " + dp[m][n]);
        System.out.println("  Similarity Index: " + (100 - (dp[m][n] * 100 / Math.max(m, n))) + "%");
    }

    // =========================================================================
    //  DP 5: MATRIX CHAIN MULTIPLICATION
    // =========================================================================
    public static void demonstrateMatrixChain(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO6 – Matrix Chain Multiplication (MCM)     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        int[] arr = {10, 20, 30, 40, 30};
        System.out.println("  Itinerary Pipeline Multi-stage Assessment Sizes: " + Arrays.toString(arr));

        int n = arr.length;
        int[][] m = new int[n][n];

        for (int i = 1; i < n; i++) m[i][i] = 0;

        for (int L = 2; L < n; L++) {
            for (int i = 1; i < n - L + 1; i++) {
                int j = i + L - 1;
                m[i][j] = Integer.MAX_VALUE;
                for (int k = i; k <= j - 1; k++) {
                    int q = m[i][k] + m[k + 1][j] + arr[i - 1] * arr[k] * arr[j];
                    if (q < m[i][j]) m[i][j] = q;
                }
            }
        }

        System.out.println("\n  ✓ Minimum multiplication computations required: " + m[1][n - 1]);
    }

    public static void greedyVsDPComparison() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO6 – Greedy vs Dynamic Programming (DP)  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println("\n  Greedy Choice Strategy:");
        System.out.println("    - Makes the locally optimal choice at each stage.");
        System.out.println("    - Fast, O(N log N) or O(N), but does not guarantee global optimum for all problems.");
        System.out.println("    - Examples: Fractional Knapsack, Huffman, Kruskal/Prim MST, Dijkstra.");
        System.out.println("\n  Dynamic Programming (DP):");
        System.out.println("    - Explores all subproblems and stores their results to avoid redundant calculations.");
        System.out.println("    - Guarantees the globally optimal solution.");
        System.out.println("    - Examples: 0/1 Knapsack, LCS, LIS, Floyd-Warshall, Edit Distance.");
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
