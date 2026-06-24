import java.util.*;
import java.io.*;
import models.*;
import trees.*;
import graphs.*;
import sorting.*;
import algorithms.*;

/**
 * Main.java - Entry point, data I/O, and role-based CLI menu
 * for the TourPlan Smart Tourism & Travel Itinerary Optimization System.
 *

 */
public class Main {

    static List<Destination> destinations = new ArrayList<>();
    static List<Booking>     bookings     = new ArrayList<>();
    static List<Route>       routes       = new ArrayList<>();
    static List<Activity>    activities   = new ArrayList<>();
    static int[] seasonalVisitors         = new int[5]; // Summer, Winter, Monsoon, Spring, Autumn

    static final String DATA_DIR = "data/";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        loadAllData();
        mainMenu();
        saveAllData();
        System.out.println("\n  Data saved. Thank you for using TourPlan!");
    }

    static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║       TOURPLAN – Smart Tourism Optimization System           ║");
        System.out.println("  ║                  DSA Project – 2025-2026                    ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    static void mainMenu() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════╗");
            System.out.println("  ║          MAIN MENU               ║");
            System.out.println("  ╠══════════════════════════════════╣");
            System.out.println("  ║  1.  Tourist Portal              ║");
            System.out.println("  ║  2.  Travel Agency Portal        ║");
            System.out.println("  ║  3.  Admin / Analytics Portal    ║");
            System.out.println("  ║  4.  DSA Modules Menu (CO1-CO6)  ║");
            System.out.println("  ║  0.  Exit                        ║");
            System.out.println("  ╚══════════════════════════════════╝");
            System.out.print("  Select Role: ");
            int ch = readInt();
            switch (ch) {
                case 1: touristPortal(); break;
                case 2: agencyPortal(); break;
                case 3: adminPortal(); break;
                case 4: dsaModulesMenu(); break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  TOURIST PORTAL
    // =========================================================================
    static void touristPortal() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════╗");
            System.out.println("  ║            TOURIST PORTAL                ║");
            System.out.println("  ╠══════════════════════════════════════════╣");
            System.out.println("  ║  1.  Search Destination by ID (BST - CO1)║");
            System.out.println("  ║  2.  Search Hotel Price Range (B+ - CO2) ║");
            System.out.println("  ║  3.  Book Hotel Room (AVL - CO1)         ║");
            System.out.println("  ║  4.  Optimize Daily Itinerary (Greedy -6)║");
            System.out.println("  ║  5.  Optimize Budget (Knapsack - CO6)    ║");
            System.out.println("  ║  6.  Fuzzy Destination Search (Edit - CO6)║");
            System.out.println("  ║  7.  Find Shortest Route (Dijkstra - CO4)║");
            System.out.println("  ║  0.  Back                                ║");
            System.out.println("  ╚══════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1:
                    System.out.print("  Enter Destination ID Number (e.g. 1): ");
                    int id = readInt();
                    String name = TreeStructures.destinationBST.search(id);
                    System.out.println(name != null ? "  ✓ Found Destination: " + name : "  ✗ Destination not found.");
                    break;
                case 2:
                    System.out.print("  Enter Min Budget Price (Rs): "); int minP = readInt();
                    System.out.print("  Enter Max Budget Price (Rs): "); int maxP = readInt();
                    List<String> list = MultiWayTrees.hotelPriceBPlusTree.rangeQuery(minP, maxP);
                    System.out.println("\n  Accommodations in range:");
                    for (String s : list) System.out.println("    " + s);
                    break;
                case 3:
                    bookHotel();
                    break;
                case 4:
                    GreedyDP.demonstrateActivitySelection(sc, activities);
                    break;
                case 5:
                    GreedyDP.demonstrateFractionalKnapsack(sc);
                    break;
                case 6:
                    GreedyDP.demonstrateEditDistance(sc);
                    break;
                case 7:
                    ShortestPaths.demonstrateDijkstra(sc);
                    break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void bookHotel() {
        System.out.println("\n  -- Book Travel Hotel --");
        String nextId = "B" + String.format("%03d", bookings.size() + 1);
        System.out.print("  Enter your Name: "); String name = sc.nextLine().trim();
        System.out.print("  Enter Hotel Name: "); String hotel = sc.nextLine().trim();
        System.out.print("  Enter Price (Rs): "); int price = readInt();
        String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        Booking b = new Booking(nextId, name, hotel, price, date);
        bookings.add(b);
        // insert into AVL
        int numId = Integer.parseInt(nextId.substring(1));
        TreeStructures.bookingAVL.insert(numId, name + " @ " + hotel + " (Rs." + price + ")");
        // insert into B+ tree
        MultiWayTrees.hotelPriceBPlusTree.insert(price, name + " @ " + hotel);
        System.out.println("  ✓ Hotel booked successfully! Booking ID: " + nextId);
    }

    // =========================================================================
    //  TRAVEL AGENCY PORTAL
    // =========================================================================
    static void agencyPortal() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════╗");
            System.out.println("  ║          TRAVEL AGENCY PORTAL            ║");
            System.out.println("  ╠══════════════════════════════════════════╣");
            System.out.println("  ║  1.  Add Destination Profile             ║");
            System.out.println("  ║  2.  Rank Destinations by Rating (CO5)   ║");
            System.out.println("  ║  3.  Compute Optimal Spanning MST (CO3)  ║");
            System.out.println("  ║  4.  Itinerary Schedule Prereqs (CO4)    ║");
            System.out.println("  ║  5.  View All Destinations               ║");
            System.out.println("  ║  0.  Back                                ║");
            System.out.println("  ╚══════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1:
                    addDestination();
                    break;
                case 2:
                    List<Destination> list = new ArrayList<>(destinations);
                    SortingAlgorithms.quickSort(list, (d1, d2) -> Double.compare(d2.rating, d1.rating));
                    System.out.println("\n  Destination Popularity Ranking:");
                    for (int i = 0; i < list.size(); i++) {
                        System.out.printf("    #%d: %s (Rating: %.1f)%n", i + 1, list.get(i).name, list.get(i).rating);
                    }
                    break;
                case 3:
                    GraphTraversals.demonstrateMST(sc);
                    break;
                case 4:
                    ShortestPaths.demonstrateTopologicalSort(sc);
                    break;
                case 5:
                    System.out.println("\n  All Destinations:");
                    for (Destination d : destinations) System.out.println("    " + d);
                    break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void addDestination() {
        System.out.println("\n  -- Add New Destination --");
        String nextId = "D" + String.format("%03d", destinations.size() + 1);
        System.out.print("  Name: "); String name = sc.nextLine().trim();
        System.out.print("  Country: "); String country = sc.nextLine().trim();
        System.out.print("  Description: "); String desc = sc.nextLine().trim();
        System.out.print("  Rating (0.0 to 5.0): "); double rat = Double.parseDouble(sc.nextLine().trim());
        Destination d = new Destination(nextId, name, country, desc, rat);
        destinations.add(d);
        // insert into BST
        int numId = Integer.parseInt(nextId.substring(1));
        TreeStructures.destinationBST.insert(numId, name, country);
        // insert into BTree
        MultiWayTrees.bTree.insert(numId, name + " (" + country + ")");
        System.out.println("  ✓ Destination added successfully with ID: " + nextId);
    }

    // =========================================================================
    //  ADMIN / ANALYTICS PORTAL
    // =========================================================================
    static void adminPortal() {
        while (true) {
            System.out.println("\n  ╔════════════════════════════════════════════╗");
            System.out.println("  ║          ADMIN / ANALYTICS PORTAL          ║");
            System.out.println("  ╠════════════════════════════════════════════╣");
            System.out.println("  ║  1.  Seasonal Visitor Range Sum (ST - CO2) ║");
            System.out.println("  ║  2.  Cumulative Booking Rev Sum (BIT - CO2)║");
            System.out.println("  ║  3.  All-Pairs Shortest Distances (FW - CO4)║");
            System.out.println("  ║  4.  kosaraju strongly connect zones (CO3) ║");
            System.out.println("  ║  5.  Run Sorting Algorithms Benchmark (CO5)║");
            System.out.println("  ║  6.  Show System Stats Summary             ║");
            System.out.println("  ║  0.  Back                                  ║");
            System.out.println("  ╚════════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1:
                    MultiWayTrees.demonstrateSegmentTree(sc, seasonalVisitors);
                    break;
                case 2:
                    MultiWayTrees.demonstrateFenwickTree(sc, bookings);
                    break;
                case 3:
                    ShortestPaths.demonstrateFloydWarshall(sc);
                    break;
                case 4:
                    GraphTraversals.demonstrateSCC(sc);
                    break;
                case 5:
                    SortingAlgorithms.runBenchmark(destinations);
                    break;
                case 6:
                    showStats();
                    break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void showStats() {
        System.out.println("\n  ╔══════════════════════════════════╗");
        System.out.println("  ║         SYSTEM STATISTICS        ║");
        System.out.println("  ╠══════════════════════════════════╣");
        System.out.printf ("  ║  Destinations: %-17d║%n", destinations.size());
        System.out.printf ("  ║  Bookings    : %-17d║%n", bookings.size());
        System.out.printf ("  ║  Routes      : %-17d║%n", routes.size());
        System.out.printf ("  ║  Activities  : %-17d║%n", activities.size());
        System.out.println("  ╚══════════════════════════════════╝");
    }

    // =========================================================================
    //  DSA MODULES MENU
    // =========================================================================
    static void dsaModulesMenu() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════════════════╗");
            System.out.println("  ║              DSA MODULES  (All 6 COs)                ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO1 – BST & AVL Trees                               ║");
            System.out.println("  ║    1.  BST Operations (Destination Index)            ║");
            System.out.println("  ║    2.  AVL Tree Operations (Booking Balanced Index)  ║");
            System.out.println("  ║    3.  BST vs AVL Comparison                         ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO2 – Multi-Way Trees & Range Queries               ║");
            System.out.println("  ║    4.  B-Tree Demo (Destination Index)               ║");
            System.out.println("  ║    5.  B+ Tree Demo (Hotel Prices Range query)       ║");
            System.out.println("  ║    6.  Segment Tree (Seasonal Visitors sum/min)      ║");
            System.out.println("  ║    7.  Fenwick Tree / BIT (Cumulative Booking sums)  ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO3 – Graph Traversals & MST                        ║");
            System.out.println("  ║    8.  BFS & DFS on Tourism Network                  ║");
            System.out.println("  ║    9.  MST: Kruskal & Prim                           ║");
            System.out.println("  ║   10.  SCC – Kosaraju's Algorithm                   ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO4 – Shortest Path Algorithms                      ║");
            System.out.println("  ║   11.  Dijkstra – Shortest Travel Route              ║");
            System.out.println("  ║   12.  Bellman-Ford – Promotional Cost Routes       ║");
            System.out.println("  ║   13.  Floyd-Warshall – All-Pairs Route Matrix      ║");
            System.out.println("  ║   14.  Algorithm Comparison (Dijkstra/BF/FW)        ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO5 – Sorting Algorithms & Benchmarking             ║");
            System.out.println("  ║   15.  Sorting Demo & Package Sorting                ║");
            System.out.println("  ║   16.  Full Sorting Benchmark                        ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║  CO6 – Greedy & Dynamic Programming                  ║");
            System.out.println("  ║   17.  Activity Selection (Sightseeing scheduler)     ║");
            System.out.println("  ║   18.  Fractional Knapsack (Attractions package)     ║");
            System.out.println("  ║   19.  Huffman Coding (Itinerary text compression)   ║");
            System.out.println("  ║   20.  Coin Change (Travel Cash note divider)       ║");
            System.out.println("  ║   21.  0/1 Knapsack (Tour Packages within budget)    ║");
            System.out.println("  ║   22.  LCS (Itinerary Matching)                      ║");
            System.out.println("  ║   23.  LIS (Visitor Growth Progression)              ║");
            System.out.println("  ║   24.  Edit Distance (Fuzzy Name match search)       ║");
            System.out.println("  ║   25.  Matrix Chain Multiplication                   ║");
            System.out.println("  ║   26.  Greedy vs DP Comparison                       ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.println("  ║    0.  Back to Main Menu                             ║");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case  1: TreeStructures.demonstrateBST(sc, destinations); break;
                case  2: TreeStructures.demonstrateAVL(sc, bookings); break;
                case  3: TreeStructures.showBSTvsAVL(); break;
                case  4: MultiWayTrees.demonstrateBTree(sc, destinations); break;
                case  5: MultiWayTrees.demonstrateBPlusTree(sc, bookings); break;
                case  6: MultiWayTrees.demonstrateSegmentTree(sc, seasonalVisitors); break;
                case  7: MultiWayTrees.demonstrateFenwickTree(sc, bookings); break;
                case  8: GraphTraversals.demonstrateBFSDFS(sc, destinations); break;
                case  9: GraphTraversals.demonstrateMST(sc); break;
                case 10: GraphTraversals.demonstrateSCC(sc); break;
                case 11: ShortestPaths.demonstrateDijkstra(sc); break;
                case 12: ShortestPaths.demonstrateBellmanFord(sc); break;
                case 13: ShortestPaths.demonstrateFloydWarshall(sc); break;
                case 14: ShortestPaths.compareAlgorithms(); break;
                case 15: SortingAlgorithms.demonstrateSorting(sc, destinations, bookings); break;
                case 16: SortingAlgorithms.runBenchmark(destinations); break;
                case 17: GreedyDP.demonstrateActivitySelection(sc, activities); break;
                case 18: GreedyDP.demonstrateFractionalKnapsack(sc); break;
                case 19: GreedyDP.demonstrateHuffman(sc); break;
                case 20: GreedyDP.demonstrateCoinChange(sc); break;
                case 21: GreedyDP.demonstrate01Knapsack(sc); break;
                case 22: GreedyDP.demonstrateLCS(sc); break;
                case 23: GreedyDP.demonstrateLIS(sc); break;
                case 24: GreedyDP.demonstrateEditDistance(sc); break;
                case 25: GreedyDP.demonstrateMatrixChain(sc); break;
                case 26: GreedyDP.greedyVsDPComparison(); break;
                case  0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  DATA I/O PARSING
    // =========================================================================
    static void loadAllData() {
        System.out.println("  Loading TourPlan data...");
        loadDestinations();
        loadBookings();
        loadRoutes();
        loadActivities();
        loadAnalytics();
        System.out.println("  ✓ All data loaded successfully.");
        System.out.printf("    Destinations:%d  Bookings:%d  Routes:%d  Activities:%d%n%n",
                destinations.size(), bookings.size(), routes.size(), activities.size());

        // Preload Tree Indexes
        TreeStructures.loadDestinationsIntoBST(destinations);
        TreeStructures.loadBookingsIntoAVL(bookings);
        MultiWayTrees.loadBTree(destinations);
        MultiWayTrees.loadBPlusTree(bookings);
    }

    static void loadDestinations() {
        destinations.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "destinations.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 5) {
                    destinations.add(new Destination(p[0], p[1], p[2], p[3], Double.parseDouble(p[4].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] destinations.txt not found."); }
    }

    static void loadBookings() {
        bookings.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "bookings.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 5) {
                    bookings.add(new Booking(p[0], p[1], p[2], Integer.parseInt(p[3].trim()), p[4]));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] bookings.txt not found."); }
    }

    static void loadRoutes() {
        routes.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "routes.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 4) {
                    routes.add(new Route(p[0], p[1], Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] routes.txt not found."); }
    }

    static void loadActivities() {
        activities.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "activities.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 6) {
                    activities.add(new Activity(p[0], p[1], p[2],
                            Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim()), Integer.parseInt(p[5].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] activities.txt not found."); }
    }

    static void loadAnalytics() {
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "analytics.txt"))) {
            String line;
            int idx = 0;
            while ((line = br.readLine()) != null && idx < 5) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 2) {
                    seasonalVisitors[idx++] = Integer.parseInt(p[1].trim());
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] analytics.txt not found."); }
    }

    static void saveAllData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "destinations.txt"))) {
            for (Destination d : destinations) {
                pw.println(d.id + "|" + d.name + "|" + d.country + "|" + d.description + "|" + d.rating);
            }
        } catch (IOException e) { System.out.println("  [WARN] Save destinations failed."); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "bookings.txt"))) {
            for (Booking b : bookings) {
                pw.println(b.id + "|" + b.customerName + "|" + b.hotelName + "|" + b.price + "|" + b.date);
            }
        } catch (IOException e) { System.out.println("  [WARN] Save bookings failed."); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "routes.txt"))) {
            for (Route r : routes) {
                pw.println(r.source + "|" + r.destination + "|" + r.cost + "|" + r.timeHours);
            }
        } catch (IOException e) { System.out.println("  [WARN] Save routes failed."); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "activities.txt"))) {
            for (Activity a : activities) {
                pw.println(a.id + "|" + a.destinationId + "|" + a.name + "|" + a.cost + "|" + a.startTime + "|" + a.endTime);
            }
        } catch (IOException e) { System.out.println("  [WARN] Save activities failed."); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "analytics.txt"))) {
            String[] seasons = {"Summer", "Winter", "Monsoon", "Spring", "Autumn"};
            for (int i = 0; i < 5; i++) {
                pw.println(seasons[i] + "|" + seasonalVisitors[i]);
            }
        } catch (IOException e) { System.out.println("  [WARN] Save analytics failed."); }
    }

    static int readInt() {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
