package graphs;

import java.util.*;
import models.Destination;

/**
 * CO3 - GraphTraversals.java
 * Implements Graph representations, BFS, DFS, MST (Kruskal & Prim),
 * Topological Sort, and Strongly Connected Components (Kosaraju's)
 * for the TourPlan Smart Tourism System.
 *
 * Mapped to TourPlan:
 *   BFS/DFS          -> Hop distance and reachability between destination attraction points.
 *   MST (Kruskal/Prim) -> Minimum cost connectivity spanning tree of the tourism network.
 *   Topological Sort -> Prerequisite sequence of travel planning items.
 *   SCC (Kosaraju)   -> Strongly connected regional tour circles (mutual accessibility).
 *
 */
public class GraphTraversals {

    static class TourGraph {
        Map<String, List<Edge>> adjList = new HashMap<>();

        static class Edge {
            String dest;
            int weight;
            Edge(String dest, int weight) {
                this.dest = dest;
                this.weight = weight;
            }
        }

        void addVertex(String label) {
            adjList.putIfAbsent(label, new ArrayList<>());
        }

        void addEdge(String src, String dest, int weight, boolean bidirectional) {
            addVertex(src);
            addVertex(dest);
            adjList.get(src).add(new Edge(dest, weight));
            if (bidirectional) {
                adjList.get(dest).add(new Edge(src, weight));
            }
        }

        List<String> getVertices() {
            return new ArrayList<>(adjList.keySet());
        }
    }

    private static TourGraph undirectedGraph = new TourGraph();
    private static TourGraph directedGraph = new TourGraph();

    private static void buildGraphs(List<Destination> destinations) {
        undirectedGraph.adjList.clear();
        directedGraph.adjList.clear();

        for (Destination d : destinations) {
            undirectedGraph.addVertex(d.name);
            directedGraph.addVertex(d.name);
        }

        // Add pre-loaded routes
        // E.g. Bangalore -> Paris (weight 10 hours or Rs.45,000)
        // Let's use cost / 1000 or hours as weight. Let's use hours as weight (easier to read)
        String[][] links = {
            {"Bangalore", "Paris", "10"},
            {"Paris", "Tokyo", "12"},
            {"Tokyo", "Sydney", "9"},
            {"Bangalore", "Sydney", "8"},
            {"Bangalore", "New York", "18"},
            {"New York", "London", "7"},
            {"London", "Rome", "3"},
            {"Rome", "Cairo", "4"},
            {"Cairo", "Dubai", "3"},
            {"Dubai", "Bangalore", "4"},
            {"Paris", "London", "2"}
        };

        for (String[] link : links) {
            String src = link[0];
            String dest = link[1];
            int w = Integer.parseInt(link[2]);

            // Add vertices if not exist
            undirectedGraph.addVertex(src);
            undirectedGraph.addVertex(dest);
            directedGraph.addVertex(src);
            directedGraph.addVertex(dest);

            undirectedGraph.addEdge(src, dest, w, true);
            directedGraph.addEdge(src, dest, w, false);
        }
    }

    // =========================================================================
    //  BFS & DFS
    // =========================================================================
    public static void demonstrateBFSDFS(Scanner sc, List<Destination> destinations) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO3 – BFS & DFS Tourism Network Traversals║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        buildGraphs(destinations);

        List<String> vertices = undirectedGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  No destination data available.");
            return;
        }

        while (true) {
            System.out.println("\n  BFS/DFS Operations:");
            System.out.println("  1. Find Shortest Path by Hop Distance (BFS)");
            System.out.println("  2. Discover Connected Tourism Circuits (DFS)");
            System.out.println("  3. List All Destination Points in Graph");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Source Destination: ");
                    String src = sc.nextLine().trim();
                    System.out.print("  Enter Target Destination: ");
                    String dest = sc.nextLine().trim();
                    
                    String realSrc = findMatch(src, vertices);
                    String realDest = findMatch(dest, vertices);

                    if (realSrc == null || realDest == null) {
                        System.out.println("  [!] One or both destinations not found in graph.");
                    } else {
                        runBFS(realSrc, realDest);
                    }
                    break;
                case 2:
                    runDFSComponents();
                    break;
                case 3:
                    System.out.println("  Destination Points in Graph (" + vertices.size() + "):");
                    for (int i = 0; i < vertices.size(); i++) {
                        System.out.print(vertices.get(i) + (i == vertices.size() - 1 ? "" : ", "));
                        if ((i + 1) % 6 == 0) System.out.println();
                    }
                    System.out.println();
                    break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private static String findMatch(String name, List<String> vertices) {
        for (String v : vertices) {
            if (v.equalsIgnoreCase(name)) return v;
        }
        return null;
    }

    private static void runBFS(String start, String target) {
        Map<String, String> parent = new HashMap<>();
        Queue<String> q = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        q.add(start);
        visited.add(start);
        boolean found = false;

        while (!q.isEmpty()) {
            String curr = q.poll();
            if (curr.equals(target)) {
                found = true;
                break;
            }

            for (TourGraph.Edge e : undirectedGraph.adjList.getOrDefault(curr, new ArrayList<>())) {
                if (!visited.contains(e.dest)) {
                    visited.add(e.dest);
                    parent.put(e.dest, curr);
                    q.add(e.dest);
                }
            }
        }

        if (found) {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  ✓ Path found: " + String.join(" ➔ ", path));
            System.out.println("    Hop count (transfers): " + (path.size() - 1));
        } else {
            System.out.println("  ✗ No transit pathway exists between " + start + " and " + target);
        }
    }

    private static void runDFSComponents() {
        Set<String> visited = new HashSet<>();
        List<List<String>> components = new ArrayList<>();

        for (String v : undirectedGraph.getVertices()) {
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfsVisit(v, visited, comp);
                components.add(comp);
            }
        }

        System.out.println("\n  Discovered " + components.size() + " Connected Tourism Zones:");
        int id = 1;
        for (List<String> comp : components) {
            System.out.println("    Tourism Zone #" + id++ + " (" + comp.size() + " cities): " + comp);
        }
    }

    private static void dfsVisit(String u, Set<String> visited, List<String> comp) {
        visited.add(u);
        comp.add(u);
        for (TourGraph.Edge e : undirectedGraph.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                dfsVisit(e.dest, visited, comp);
            }
        }
    }

    // =========================================================================
    //  MST: Kruskal & Prim
    // =========================================================================
    public static void demonstrateMST(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO3 – Minimum Spanning Tree (MST) Demos   ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        List<String> vertices = undirectedGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  Graph empty. Please run BFS/DFS menu first to load destinations.");
            return;
        }

        while (true) {
            System.out.println("\n  MST Algorithms:");
            System.out.println("  1. Run Kruskal's MST (Designing travel loops)");
            System.out.println("  2. Run Prim's MST (Greedy connection)");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1: runKruskals(); break;
                case 2: runPrims(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    // DSU helper
    static class DSU {
        Map<String, String> parent = new HashMap<>();
        void makeSet(String val) { parent.put(val, val); }
        String find(String i) {
            if (parent.get(i).equals(i)) return i;
            String root = find(parent.get(i));
            parent.put(i, root);
            return root;
        }
        void union(String i, String j) {
            String rootI = find(i);
            String rootJ = find(j);
            if (!rootI.equals(rootJ)) parent.put(rootI, rootJ);
        }
    }

    static class KruskalEdge implements Comparable<KruskalEdge> {
        String u, v;
        int w;
        KruskalEdge(String u, String v, int w) { this.u = u; this.v = v; this.w = w; }
        @Override public int compareTo(KruskalEdge o) { return Integer.compare(this.w, o.w); }
    }

    private static void runKruskals() {
        List<KruskalEdge> edges = new ArrayList<>();
        Set<String> uniqueEdges = new HashSet<>();

        for (String u : undirectedGraph.getVertices()) {
            for (TourGraph.Edge e : undirectedGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                String key = u.compareTo(e.dest) < 0 ? u + "|" + e.dest : e.dest + "|" + u;
                if (!uniqueEdges.contains(key)) {
                    uniqueEdges.add(key);
                    edges.add(new KruskalEdge(u, e.dest, e.weight));
                }
            }
        }

        Collections.sort(edges);

        DSU dsu = new DSU();
        for (String v : undirectedGraph.getVertices()) dsu.makeSet(v);

        List<KruskalEdge> mst = new ArrayList<>();
        int totalWeight = 0;

        for (KruskalEdge edge : edges) {
            if (!dsu.find(edge.u).equals(dsu.find(edge.v))) {
                dsu.union(edge.u, edge.v);
                mst.add(edge);
                totalWeight += edge.w;
            }
        }

        System.out.println("\n  Kruskal's Optimal Travel Circuit Spanning Tree:");
        System.out.println("  " + "─".repeat(50));
        for (KruskalEdge edge : mst) {
            System.out.printf("    %-15s ◄══[%2d hrs]══► %-15s%n", edge.u, edge.w, edge.v);
        }
        System.out.println("  " + "─".repeat(50));
        System.out.println("  ✓ Total Travel Time on circuit: " + totalWeight + " hrs");
    }

    static class PrimNode implements Comparable<PrimNode> {
        String vertex, parent;
        int key;
        PrimNode(String v, String p, int k) { this.vertex = v; this.parent = p; this.key = k; }
        @Override public int compareTo(PrimNode o) { return Integer.compare(this.key, o.key); }
    }

    private static void runPrims() {
        List<String> vertices = undirectedGraph.getVertices();
        if (vertices.isEmpty()) return;

        String start = vertices.get(0);
        PriorityQueue<PrimNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        Set<String> inMST = new HashSet<>();

        for (String v : vertices) dist.put(v, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.add(new PrimNode(start, null, 0));
        int totalWeight = 0;

        System.out.println("\n  Prim's Spanning Tree Construction:");
        System.out.println("  " + "─".repeat(50));

        while (!pq.isEmpty()) {
            PrimNode node = pq.poll();
            String u = node.vertex;

            if (inMST.contains(u)) continue;
            inMST.add(u);

            if (node.parent != null) {
                System.out.printf("    %-15s ◄══[%2d hrs]══► %-15s (added to MST)%n", node.parent, node.key, u);
                totalWeight += node.key;
            }

            for (TourGraph.Edge e : undirectedGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                String v = e.dest;
                if (!inMST.contains(v) && e.weight < dist.get(v)) {
                    dist.put(v, e.weight);
                    pq.add(new PrimNode(v, u, e.weight));
                }
            }
        }
        System.out.println("  " + "─".repeat(50));
        System.out.println("  ✓ Total Spanning Tree Cost (Prim's): " + totalWeight + " hrs");
    }

    // =========================================================================
    //  SCC (Strongly Connected Components - Kosaraju's Algorithm)
    // =========================================================================
    public static void demonstrateSCC(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO3 – Strongly Connected Tourism Zones    ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        List<String> vertices = directedGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  Graph empty. Please populate graph first.");
            return;
        }

        Stack<String> stack = new Stack<>();
        Set<String> visited = new HashSet<>();
        for (String v : vertices) {
            if (!visited.contains(v)) {
                fillOrderDFS(v, visited, stack);
            }
        }

        TourGraph transpose = getTransposeGraph();
        visited.clear();
        List<List<String>> sccList = new ArrayList<>();
        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfsSCC(v, visited, component, transpose);
                sccList.add(component);
            }
        }

        System.out.println("\n  Discovered " + sccList.size() + " Strongly Connected Tour Circles (SCCs):");
        int count = 1;
        for (List<String> scc : sccList) {
            System.out.println("    Tour Circle Group #" + count++ + " (" + scc.size() + " cities): " + scc);
        }
    }

    private static void fillOrderDFS(String u, Set<String> visited, Stack<String> stack) {
        visited.add(u);
        for (TourGraph.Edge e : directedGraph.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                fillOrderDFS(e.dest, visited, stack);
            }
        }
        stack.push(u);
    }

    private static TourGraph getTransposeGraph() {
        TourGraph trans = new TourGraph();
        for (String u : directedGraph.getVertices()) trans.addVertex(u);
        for (String u : directedGraph.getVertices()) {
            for (TourGraph.Edge e : directedGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                trans.addEdge(e.dest, u, e.weight, false);
            }
        }
        return trans;
    }

    private static void dfsSCC(String u, Set<String> visited, List<String> comp, TourGraph trans) {
        visited.add(u);
        comp.add(u);
        for (TourGraph.Edge e : trans.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                dfsSCC(e.dest, visited, comp, trans);
            }
        }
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
