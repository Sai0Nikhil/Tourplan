package trees;

import java.util.*;
import models.Destination;
import models.Booking;

/**
 * CO1 - TreeStructures.java
 * Implements BST and AVL Trees for the TourPlan Smart Tourism System.
 *
 * TourPlan Integration:
 *   BST  -> Destination profiles indexed by numerical DestinationID for O(log n) lookup
 *   AVL  -> Travel/Hotel booking records indexed by BookingID for self-balanced storage
 *
 */
public class TreeStructures {

    // =========================================================================
    //  SECTION 1 : BINARY SEARCH TREE (BST)
    // =========================================================================
    static class BSTNode {
        int key; 
        String name;
        String country;
        BSTNode left, right;
        BSTNode(int k, String n, String c) { key = k; name = n; country = c; }
    }

    public static class BST {
        private BSTNode root;

        public void insert(int key, String name, String country) { root = ins(root, key, name, country); }
        private BSTNode ins(BSTNode n, int key, String name, String country) {
            if (n == null) return new BSTNode(key, name, country);
            if (key < n.key)      n.left  = ins(n.left,  key, name, country);
            else if (key > n.key) n.right = ins(n.right, key, name, country);
            else { n.name = name; n.country = country; } // update
            return n;
        }

        public String search(int key) {
            BSTNode n = root;
            while (n != null) {
                if (key == n.key) return n.name + " (" + n.country + ")";
                n = (key < n.key) ? n.left : n.right;
            }
            return null;
        }

        public void delete(int key) { root = del(root, key); }
        private BSTNode del(BSTNode n, int key) {
            if (n == null) return null;
            if      (key < n.key) n.left  = del(n.left,  key);
            else if (key > n.key) n.right = del(n.right, key);
            else {
                if (n.left  == null) return n.right;
                if (n.right == null) return n.left;
                BSTNode succ = minNode(n.right);
                n.key = succ.key; n.name = succ.name; n.country = succ.country;
                n.right = del(n.right, succ.key);
            }
            return n;
        }
        private BSTNode minNode(BSTNode n) { while (n.left != null) n = n.left; return n; }

        public List<String> inOrder()   { List<String> r=new ArrayList<>(); inO(root,r);  return r; }
        public List<String> preOrder()  { List<String> r=new ArrayList<>(); preO(root,r); return r; }
        public List<String> postOrder() { List<String> r=new ArrayList<>(); postO(root,r);return r; }
        private void inO (BSTNode n,List<String>r){if(n==null)return;inO(n.left,r);r.add("["+n.key+":"+n.name+"]");inO(n.right,r);}
        private void preO(BSTNode n,List<String>r){if(n==null)return;r.add("["+n.key+":"+n.name+"]");preO(n.left,r);preO(n.right,r);}
        private void postO(BSTNode n,List<String>r){if(n==null)return;postO(n.left,r);postO(n.right,r);r.add("["+n.key+":"+n.name+"]");}

        public int height() { return ht(root); }
        private int ht(BSTNode n) { return n==null?0:1+Math.max(ht(n.left),ht(n.right)); }

        public boolean isEmpty() { return root == null; }

        public void printTree() {
            if (root == null) { System.out.println("  (empty tree)"); return; }
            printT(root, "", true);
        }
        private void printT(BSTNode n, String pfx, boolean isLeft) {
            if (n == null) return;
            System.out.println(pfx + (isLeft ? "├── " : "└── ") + n.key + " : " + n.name);
            printT(n.left,  pfx + (isLeft ? "│   " : "    "), true);
            printT(n.right, pfx + (isLeft ? "│   " : "    "), false);
        }
    }

    // =========================================================================
    //  SECTION 2 : AVL TREE (Self-Balancing BST)
    // =========================================================================
    static class AVLNode {
        int key, height; 
        String details;
        AVLNode left, right;
        AVLNode(int k, String d) { key=k; details=d; height=1; }
    }

    public static class AVLTree {
        private AVLNode root;
        private int rotCount = 0;

        private int ht(AVLNode n)  { return n==null?0:n.height; }
        private int bf(AVLNode n)  { return n==null?0:ht(n.left)-ht(n.right); }
        private void upH(AVLNode n){ n.height=1+Math.max(ht(n.left),ht(n.right)); }

        private AVLNode rRight(AVLNode y) {
            rotCount++;
            System.out.println("  [AVL] LL → Right-Rotate on " + y.key);
            AVLNode x=y.left, T2=x.right;
            x.right=y; y.left=T2; upH(y); upH(x); return x;
        }

        private AVLNode rLeft(AVLNode x) {
            rotCount++;
            System.out.println("  [AVL] RR → Left-Rotate on " + x.key);
            AVLNode y=x.right, T2=y.left;
            y.left=x; x.right=T2; upH(x); upH(y); return y;
        }

        private AVLNode balance(AVLNode n) {
            upH(n);
            int b = bf(n);
            if (b > 1) {
                if (bf(n.left) < 0) { System.out.println("  [AVL] LR case"); n.left = rLeft(n.left); }
                return rRight(n);
            }
            if (b < -1) {
                if (bf(n.right) > 0) { System.out.println("  [AVL] RL case"); n.right = rRight(n.right); }
                return rLeft(n);
            }
            return n;
        }

        public void insert(int key, String details) { root = ins(root, key, details); }
        private AVLNode ins(AVLNode n, int key, String details) {
            if (n == null) return new AVLNode(key, details);
            if      (key < n.key) n.left  = ins(n.left,  key, details);
            else if (key > n.key) n.right = ins(n.right, key, details);
            else { n.details = details; return n; }
            return balance(n);
        }

        public void delete(int key) { root = del(root, key); }
        private AVLNode del(AVLNode n, int key) {
            if (n == null) return null;
            if      (key < n.key) n.left  = del(n.left,  key);
            else if (key > n.key) n.right = del(n.right, key);
            else {
                if (n.left==null||n.right==null) n=(n.left!=null)?n.left:n.right;
                else { AVLNode s=minN(n.right); n.key=s.key; n.details=s.details; n.right=del(n.right,s.key); }
            }
            return n==null ? null : balance(n);
        }
        private AVLNode minN(AVLNode n){while(n.left!=null)n=n.left;return n;}

        public String search(int key) {
            AVLNode n=root;
            while(n!=null){
                if(key==n.key) return n.details;
                n=(key<n.key)?n.left:n.right;
            }
            return null;
        }

        public List<String> inOrder() {
            List<String> r = new ArrayList<>();
            inO(root, r); return r;
        }
        private void inO(AVLNode n, List<String> r) {
            if (n==null) return;
            inO(n.left, r);
            r.add("["+n.key+":"+n.details+" h="+n.height+" bf="+bf(n)+"]");
            inO(n.right, r);
        }

        public int getRotationCount() { return rotCount; }
        public boolean isEmpty()      { return root == null; }

        public void printTree() {
            if (root==null){ System.out.println("  (empty)"); return; }
            printT(root, "", true);
        }
        private void printT(AVLNode n, String pfx, boolean isLeft) {
            if (n==null) return;
            System.out.println(pfx+(isLeft?"├── ":"└── ")+n.key+":"+n.details
                    +" [h="+n.height+", bf="+bf(n)+"]");
            printT(n.left,  pfx+(isLeft?"│   ":"    "), true);
            printT(n.right, pfx+(isLeft?"│   ":"    "), false);
        }
    }

    // =========================================================================
    //  SHARED TREE INSTANCES & LOADER FOR TOURPLAN
    // =========================================================================
    public static BST     destinationBST = new BST();
    public static AVLTree bookingAVL     = new AVLTree();

    public static void loadDestinationsIntoBST(List<Destination> list) {
        for (Destination d : list) {
            try {
                int id = Integer.parseInt(d.id.replaceAll("[^0-9]", ""));
                destinationBST.insert(id, d.name, d.country);
            } catch (NumberFormatException ignored) {}
        }
        System.out.println("  ✓ " + list.size() + " destinations loaded into BST.");
    }

    public static void loadBookingsIntoAVL(List<Booking> list) {
        for (Booking b : list) {
            try {
                int id = Integer.parseInt(b.id.replaceAll("[^0-9]", ""));
                bookingAVL.insert(id, b.customerName + " -> " + b.hotelName + " (Rs." + b.price + ")");
            } catch (NumberFormatException ignored) {}
        }
        System.out.println("  ✓ " + list.size() + " booking records loaded into AVL Tree.");
    }

    // Interactive BST Demo
    public static void demonstrateBST(Scanner sc, List<Destination> destinations) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║  CO1 – BST : Destination Directory Index         ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        if (destinationBST.isEmpty()) loadDestinationsIntoBST(destinations);

        while (true) {
            System.out.println("\n  BST Operations:");
            System.out.println("  1. Insert Destination");
            System.out.println("  2. Search by ID");
            System.out.println("  3. Delete by ID");
            System.out.println("  4. InOrder Traversal  (sorted)");
            System.out.println("  5. Print Tree Structure");
            System.out.println("  6. BST Height");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Destination ID (number): "); int did = safeInt(sc);
                    System.out.print("  Name: "); String dn = sc.nextLine().trim();
                    System.out.print("  Country: "); String dc = sc.nextLine().trim();
                    destinationBST.insert(did, dn, dc);
                    System.out.println("  ✓ Inserted [" + did + " -> " + dn + "]");
                    break;
                case 2:
                    System.out.print("  Search ID: "); int sid = safeInt(sc);
                    String r = destinationBST.search(sid);
                    System.out.println(r != null ? "  ✓ Found: " + r : "  ✗ Not found");
                    break;
                case 3:
                    System.out.print("  Delete ID: "); int delid = safeInt(sc);
                    destinationBST.delete(delid);
                    System.out.println("  ✓ Deleted ID " + delid);
                    break;
                case 4: System.out.println("  InOrder  : " + destinationBST.inOrder()); break;
                case 5: destinationBST.printTree(); break;
                case 6: System.out.println("  Height = " + destinationBST.height()); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    // Interactive AVL Demo
    public static void demonstrateAVL(Scanner sc, List<Booking> bookings) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║  CO1 – AVL : Balanced Booking Records Index      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        if (bookingAVL.isEmpty()) loadBookingsIntoAVL(bookings);

        while (true) {
            System.out.println("\n  AVL Operations:");
            System.out.println("  1. Insert Booking");
            System.out.println("  2. Search by Booking ID");
            System.out.println("  3. Delete by Booking ID");
            System.out.println("  4. InOrder (Balanced Structure)");
            System.out.println("  5. Print Balanced Tree");
            System.out.println("  6. Rotation Counts");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Booking ID (number): "); int bid = safeInt(sc);
                    System.out.print("  Booking Details (Customer -> Hotel): "); String details = sc.nextLine().trim();
                    bookingAVL.insert(bid, details);
                    System.out.println("  ✓ Inserted Booking " + bid);
                    break;
                case 2:
                    System.out.print("  Search Booking ID: "); int sbid = safeInt(sc);
                    String val = bookingAVL.search(sbid);
                    System.out.println(val != null ? "  ✓ Found: " + val : "  ✗ Not found");
                    break;
                case 3:
                    System.out.print("  Delete Booking ID: "); int dbid = safeInt(sc);
                    bookingAVL.delete(dbid);
                    System.out.println("  ✓ Deleted Booking " + dbid);
                    break;
                case 4: System.out.println("  InOrder  : " + bookingAVL.inOrder()); break;
                case 5: bookingAVL.printTree(); break;
                case 6: System.out.println("  Total Rotations performed: " + bookingAVL.getRotationCount()); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    public static void showBSTvsAVL() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        BST vs AVL Comparison (Theoretical)       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println("  - BST (Binary Search Tree):");
        System.out.println("    * Average Case Time Complexity: O(log n) for search, insert, and delete.");
        System.out.println("    * Worst Case Time Complexity  : O(n) (when elements are inserted in sorted order, creating a skewed tree).");
        System.out.println("  - AVL Tree (Self-Balancing BST):");
        System.out.println("    * Guaranteed Worst Case Complexity: O(log n) for all search, insert, and delete operations.");
        System.out.println("    * Maintains balance factor |height(left) - height(right)| <= 1 at every node via rotation checks.");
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
