package graphs;

import java.util.*;

/**
 * CO4 - ShortestPaths.java
 * Implements Dijkstra, Bellman-Ford, and Floyd-Warshall shortest path algorithms
 * for the TourPlan Smart Tourism System.
 *
 * Mapped to TourPlan:
 *   Dijkstra       -> Single-source shortest path for travel routes.
 *   Bellman-Ford   -> Dynamic route costs accommodating promotional discounts (negative edge weights).
 *   Floyd-Warshall -> All-pairs travel route matrix between all destinations.
 *   Topological Sort -> Travel planning prerequisite sequence scheduling.
 *
 */
public class ShortestPaths {

    static class Edge {
        String src, dest;
        int weight;
        Edge(String src, String dest, int weight) {
            this.src = src; this.dest = dest; this.weight = weight;
        }
    }

    private static final String[] DESTINATIONS = {
        "Bangalore", "Paris", "Tokyo", "Sydney", "New York", "London", "Rome", "Cairo", "Dubai"
    };

    private static Map<String, List<Edge>> adjList = new HashMap<>();
    private static List<Edge> allEdges = new ArrayList<>();

    static {
        for (String d : DESTINATIONS) {
            adjList.put(d, new ArrayList<>());
        }
        // Flight durations/costs equivalent values
        addEdge("Bangalore", "Paris", 10);
        addEdge("Paris", "Tokyo", 12);
        addEdge("Bangalore", "Sydney", 8);
        addEdge("Tokyo", "Sydney", 9);
        addEdge("Bangalore", "New York", 18);
        addEdge("New York", "London", 7);
        addEdge("London", "Rome", 3);
        addEdge("Rome", "Cairo", 4);
        addEdge("Cairo", "Dubai", 3);
        addEdge("Dubai", "Bangalore", 4);
        addEdge("Paris", "London", 2);
    }

    private static void addEdge(String src, String dest, int w) {
        Edge e = new Edge(src, dest, w);
        adjList.putIfAbsent(src, new ArrayList<>());
        adjList.putIfAbsent(dest, new ArrayList<>());
        adjList.get(src).add(e);
        allEdges.add(e);
    }

    // =========================================================================
    //  DIJKSTRA'S ALGORITHM
    // =========================================================================
    public static void demonstrateDijkstra(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Dijkstra Shortest Travel Route      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Starting City (e.g. Bangalore): ");
        String start = matchCity(sc.nextLine().trim());
        System.out.print("  Enter Target City (e.g. Rome): ");
        String target = matchCity(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid starting or target city.");
            return;
        }

        runDijkstra(start, target);
    }

    static class DijkstraNode implements Comparable<DijkstraNode> {
        String vertex;
        int dist;
        DijkstraNode(String v, int d) { this.vertex = v; this.dist = d; }
        @Override public int compareTo(DijkstraNode o) { return Integer.compare(this.dist, o.dist); }
    }

    private static void runDijkstra(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String s : adjList.keySet()) dist.put(s, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));

        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;

            if (visited.contains(u)) continue;
            visited.add(u);

            if (u.equals(target)) break;

            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                if (!visited.contains(e.dest)) {
                    int newDist = dist.get(u) + e.weight;
                    if (newDist < dist.get(e.dest)) {
                        dist.put(e.dest, newDist);
                        parent.put(e.dest, u);
                        pq.add(new DijkstraNode(e.dest, newDist));
                    }
                }
            }
        }

        if (dist.get(target) == Integer.MAX_VALUE) {
            System.out.println("\n  ✗ No flight route available from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  ✓ Shortest Flight Path Found:");
            System.out.println("    " + String.join(" ➔ ", path));
            System.out.println("    Total estimated duration: " + dist.get(target) + " hrs");
        }
    }

    // =========================================================================
    //  BELLMAN-FORD ALGORITHM (Dynamic cost with discounts / negative weights)
    // =========================================================================
    public static void demonstrateBellmanFord(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║    CO4 – Bellman-Ford Promotional Cost Paths     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Starting City: ");
        String start = matchCity(sc.nextLine().trim());
        System.out.print("  Enter Target City: ");
        String target = matchCity(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid city name.");
            return;
        }

        // Apply a negative synergy discount on connected tickets:
        // e.g. Bangalore -> Paris -> London gets a package discount of -5 hours/units
        List<Edge> edgesWithSynergy = new ArrayList<>(allEdges);
        for (int i = 0; i < edgesWithSynergy.size(); i++) {
            Edge old = edgesWithSynergy.get(i);
            if (old.src.equals("Paris") && old.dest.equals("London")) {
                edgesWithSynergy.set(i, new Edge("Paris", "London", -3)); // Discount!
            } else if (old.src.equals("New York") && old.dest.equals("London")) {
                edgesWithSynergy.set(i, new Edge("New York", "London", -2)); // Promo!
            }
        }

        runBellmanFord(edgesWithSynergy, start, target);
    }

    private static void runBellmanFord(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        for (String s : adjList.keySet()) dist.put(s, 1000000);
        dist.put(start, 0);

        int V = adjList.size();
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                    parent.put(e.dest, e.src);
                }
            }
        }

        boolean cycle = false;
        for (Edge e : edges) {
            if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                cycle = true;
                break;
            }
        }

        if (cycle) {
            System.out.println("\n  [!] Alert: Infinite promotional discount loops (Negative Cycle) detected!");
            return;
        }

        if (dist.get(target) == 1000000) {
            System.out.println("\n  ✗ No route from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  ✓ Career Path Found with Synergies (Negative weights):");
            System.out.println("    " + String.join(" ➔ ", path));
            System.out.println("    Estimated net travel cost factor: " + dist.get(target) + " units");
        }
    }

    // =========================================================================
    //  FLOYD-WARSHALL ALGORITHM (All-Pairs travel matrix)
    // =========================================================================
    public static void demonstrateFloydWarshall(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║     CO4 – Floyd-Warshall All-Pairs Route Matrix  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        int V = DESTINATIONS.length;
        int[][] dist = new int[V][V];

        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                dist[i][j] = (i == j) ? 0 : 1000000;
            }
        }

        for (Edge e : allEdges) {
            int uIdx = getCityIdx(e.src);
            int vIdx = getCityIdx(e.dest);
            if (uIdx != -1 && vIdx != -1) dist[uIdx][vIdx] = e.weight;
        }

        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }

        System.out.println("\n  All-Pairs Shortest Distances (Flight Hours):");
        System.out.println("  " + "─".repeat(80));
        System.out.print("  City       ");
        for (int i = 0; i < Math.min(6, V); i++) System.out.printf("| %-10.10s ", DESTINATIONS[i]);
        System.out.println("|");
        System.out.println("  " + "─".repeat(80));
        
        for (int i = 0; i < Math.min(6, V); i++) {
            System.out.printf("  %-10.10s ", DESTINATIONS[i]);
            for (int j = 0; j < Math.min(6, V); j++) {
                int d = dist[i][j];
                if (d == 1000000) System.out.printf("| %-10s ", "INF");
                else System.out.printf("| %-10d ", d);
            }
            System.out.println("|");
        }
        System.out.println("  " + "─".repeat(80));
    }

    // =========================================================================
    //  TOPOLOGICAL SORT (Itinerary Prerequisites Scheduling)
    // =========================================================================
    public static void demonstrateTopologicalSort(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Topological Itinerary Scheduling    ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // Travel checklist items
        String[] tasks = {
            "Apply Visa", "Book Flight", "Reserve Hotel", "Schedule Sightseeing",
            "Pack Bags", "Arrive Airport", "Board Plane", "Check-in Hotel"
        };

        // Graph representing dependencies
        // E.g., Apply Visa -> Book Flight -> Board Plane
        Map<String, List<String>> deps = new HashMap<>();
        for (String t : tasks) deps.put(t, new ArrayList<>());

        deps.get("Apply Visa").add("Book Flight");
        deps.get("Book Flight").add("Reserve Hotel");
        deps.get("Book Flight").add("Board Plane");
        deps.get("Reserve Hotel").add("Check-in Hotel");
        deps.get("Check-in Hotel").add("Schedule Sightseeing");
        deps.get("Pack Bags").add("Arrive Airport");
        deps.get("Arrive Airport").add("Board Plane");

        // Kahn's algorithm
        Map<String, Integer> indegree = new HashMap<>();
        for (String t : tasks) indegree.put(t, 0);

        for (String u : tasks) {
            for (String v : deps.get(u)) {
                indegree.put(v, indegree.get(v) + 1);
            }
        }

        Queue<String> q = new LinkedList<>();
        for (String t : tasks) {
            if (indegree.get(t) == 0) q.add(t);
        }

        List<String> order = new ArrayList<>();
        while (!q.isEmpty()) {
            String u = q.poll();
            order.add(u);
            for (String v : deps.get(u)) {
                indegree.put(v, indegree.get(v) - 1);
                if (indegree.get(v) == 0) q.add(v);
            }
        }

        System.out.println("\n  ✓ Recommended Travel Itinerary Prerequisites Checklist Sequence:");
        System.out.println("  " + "─".repeat(70));
        for (int i = 0; i < order.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + order.get(i));
        }
        System.out.println("  " + "─".repeat(70));
    }

    public static void compareAlgorithms() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Shortest Path Algorithms Comparison ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        int iterations = 5000;
        String start = "Bangalore";
        String target = "Rome";

        System.out.println("  Running Dijkstra, Bellman-Ford, and Floyd-Warshall " + iterations + " times...");

        long t1 = System.nanoTime();
        for (int i = 0; i < iterations; i++) runDijkstraDry(start, target);
        long t2 = System.nanoTime();
        double tDijkstra = (t2 - t1) / 1e6;

        long t3 = System.nanoTime();
        for (int i = 0; i < iterations; i++) runBFDry(allEdges, start, target);
        long t4 = System.nanoTime();
        double tBF = (t4 - t3) / 1e6;

        long t5 = System.nanoTime();
        for (int i = 0; i < iterations / 100; i++) runFWDry();
        long t6 = System.nanoTime();
        double tFW = ((t6 - t5) / 1e6) * 100;

        System.out.println("\n  Performance Results (" + iterations + " runs):");
        System.out.println("  " + "─".repeat(50));
        System.out.printf("  %-25s : %10.2f ms%n", "Dijkstra's Algorithm", tDijkstra);
        System.out.printf("  %-25s : %10.2f ms%n", "Bellman-Ford Algorithm", tBF);
        System.out.printf("  %-25s : %10.2f ms (scaled)%n", "Floyd-Warshall Algorithm", tFW);
        System.out.println("  " + "─".repeat(50));
    }

    private static void runDijkstraDry(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));
        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;
            if (u.equals(target)) break;
            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                int newDist = dist.get(u) + e.weight;
                if (newDist < dist.get(e.dest)) {
                    dist.put(e.dest, newDist);
                    pq.add(new DijkstraNode(e.dest, newDist));
                }
            }
        }
    }

    private static void runBFDry(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, 1000000);
        dist.put(start, 0);
        int V = adjList.size();
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                }
            }
        }
    }

    private static void runFWDry() {
        int V = DESTINATIONS.length;
        int[][] dist = new int[V][V];
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) dist[i][j] = (i == j) ? 0 : 1000000;
        }
        for (Edge e : allEdges) {
            int u = getCityIdx(e.src);
            int v = getCityIdx(e.dest);
            if (u != -1 && v != -1) dist[u][v] = e.weight;
        }
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
    }

    private static String matchCity(String input) {
        for (String d : DESTINATIONS) {
            if (d.equalsIgnoreCase(input)) return d;
        }
        return null;
    }

    private static int getCityIdx(String name) {
        for (int i = 0; i < DESTINATIONS.length; i++) {
            if (DESTINATIONS[i].equalsIgnoreCase(name)) return i;
        }
        return -1;
    }
}
