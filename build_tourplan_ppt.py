import os
from pptx import Presentation

# Paths
input_path = r'c:\Rushmanth_Dsa\JobMatch\JobMatch ppt.pptx'
output_path = r'c:\Rushmanth_Dsa\TourPlan\TourPlan ppt.pptx'

if not os.path.exists(input_path):
    print(f"Error: Template not found at {input_path}")
    exit(1)

prs = Presentation(input_path)

# Dictionary of replacements
replacements = {
    # Slide 1 (Title)
    "JobMatch": "TourPlan",
    "Intelligent Job Recruitment & Talent Matching System": "Smart Tourism & Travel Itinerary Optimization System",
    
    # Slide 2 (Abstract)
    "job recruitment": "tourism planning",
    "talent matching": "travel itinerary optimization",
    "job matching and hiring": "itinerary planning and hotel bookings",
    "candidate profiles, job listings, and application portfolios": "tourist destinations, transportation routes, and hotel bookings",
    "matching and scheduling analytics": "route and booking optimization analytics",
    "B+ Tree (Salary Ranges) (Salary Ranges)s": "B+ Tree (Hotel Prices)s",
    "B+ Tree (Salary Ranges)s": "B+ Tree (Hotel Prices)s",
    "B+ Tree (Salary Ranges) (Salary Ranges)": "B+ Tree (Hotel Prices)",
    "B+ Tree (Salary Ranges)": "B+ Tree (Hotel Prices)",
    "Salary Ranges": "Hotel Prices",
    "Salary Analytics": "Visitor Analytics",
    "Application Count": "Booking Count",
    "extensive candidate databases": "extensive travel and destination databases",
    "career pathways and skill recommendation networks": "travel routes and destination recommendation networks",
    "proximity-based transition path finding": "proximity-based shortest path routing",
    "recruitment decision support": "travel planning decision support",
    "recruitment services": "tourism services",
    
    # Slide 3 (Problem Statement)
    "Modern recruitment systems": "Modern tourism planning systems",
    "applicant and job listing data": "destinations, routes, and booking data",
    "Fast candidate profile searching (O(log n))": "Fast destination profile searching (O(log n))",
    "Efficient matching algorithms": "Efficient route and booking algorithms",
    "Efficient interview slot allocation": "Efficient activity slot scheduling",
    "Intelligent Recruitment System": "Smart Tourism & Itinerary System",
    
    # Slide 4 (Objectives)
    "Centralize Recruitment Management: Build a robust, scalable system to manage candidate profiles, job listings, applications, and skill networks.": "Centralize Tourism Management: Build a robust, scalable system to manage destinations, attractions, routes, and hotel bookings.",
    "Optimize Recruitment Operations: Streamline interview scheduling, candidate ranking, and match scoring to minimize hiring latency and maximize scheduling efficiency.": "Optimize Travel Operations: Streamline activity scheduling, itinerary ranking, and route matching to minimize travel duration and maximize resource efficiency.",
    "Enhance Career Pathway Analytics: Create an interconnected skill transition graph to guide candidates through skill learning paths and recommend career progressions.": "Enhance Route Connection Analytics: Create an interconnected destination route network to guide tourists through optimal paths and recommend custom tour packages.",
    
    # Slide 5 (Domain / Application Design)
    "Intelligent Job Recruitment & Talent Matching": "Smart Tourism & Travel Itinerary Optimization",
    "Java CLI with nested portals (Employer, Candidate, Admin) and DSA Modules Menu (CSV data persistence)": "Java CLI with nested portals (Tourist, Agency, Admin) and DSA Modules Menu (CSV data persistence)",
    "Candidate": "Destination",
    "Job": "Booking",
    "Employer": "Route",
    "Application": "Activity",
    "Interview": "Customer",
    "jobmatch.models": "models",
    "jobmatch.utils": "trees",
    "jobmatch.menu": "graphs",
    "jobmatch.trees": "sorting",
    "jobmatch.graphs": "algorithms",
    "jobmatch.sorting": "default (Main)",
    "jobmatch.algorithms": "N/A",
    
    # Slide 6 (Selected Data Structures & File Tree)
    "B-Tree (Job Indexing)": "B-Tree (Destination Indexing)",
    "B+ Tree (Salary Ranges) (Salary Ranges)": "B+ Tree (Hotel Prices)",
    "B+ Tree (Salary Ranges)": "B+ Tree (Hotel Prices)",
    "Segment Tree (Salary Analytics) (Salary Analytics)": "Segment Tree (Visitor Count Analytics)",
    "Segment Tree (Salary Analytics)": "Segment Tree (Visitor Count Analytics)",
    "Fenwick Tree (Application Count) (Application Count)": "Fenwick Tree (Booking Revenue Analytics)",
    "Fenwick Tree (Application Count)": "Fenwick Tree (Booking Revenue Analytics)",
    "Graph (Skill Transition Graph)": "Graph (Travel Route Network)",
    "Priority Queue (Prim's & Dijkstra)": "Priority Queue (Prim's & Dijkstra)",
    "Arrays (Sorting benchmarks) (Sorting benchmarks)": "Arrays (Sorting benchmarks)",
    "Arrays (Sorting benchmarks)": "Arrays (Sorting benchmarks)",
    
    # Slide 7 (Modules overview)
    "5 pre-loaded data files & 6 modules": "5 pre-loaded data files & 6 modules",
    "BST (Candidate ID Search) · AVL (Job Salary Index range search/insert)": "BST (Destination ID Search) · AVL (Hotel Booking Index range search/insert)",
    "B-Tree search · B+ Tree (Salary Ranges) range query · Segment & Fenwick sums": "B-Tree (Destination search) · B+ Tree (Price range query) · Segment Tree (Visitor sum) · Fenwick Tree (Revenue sum)",
    "BFS (Hop distance) · DFS (Connected skill areas) · Kruskal/Prim (MST of skill transition) · Topo Sort (Prereqs) · SCC (Kosaraju's clusters)": "BFS (Hop reachability) · DFS (Connected components) · Kruskal/Prim (MST travel circuit) · Topo Sort (Itinerary prerequisite checklist) · SCC (Kosaraju's tour circles)",
    "Dijkstra (Career pathways) · Bellman-Ford (Synergy discount paths) · Floyd-Warshall (All-pairs paths)": "Dijkstra (Shortest travel routes) · Bellman-Ford (Promotional cost paths) · Floyd-Warshall (All-pairs routes)",
    "Merge Sort (Candidate ranking) · Quick/Heap/Counting/Radix Sort · Sorting performance benchmarks": "Merge Sort (Package ranking) · Quick/Heap/Counting/Radix Sort · Sorting performance benchmarks",
    "Greedy (Activity Selection, Fractional Knapsack, Huffman) · DP (0/1 Knapsack, LCS, LIS, Edit Distance, MCM)": "Greedy (Sightseeing Activity Selection, Fractional Knapsack budget) · DP (0/1 Knapsack package, LCS itinerary, LIS growth, Edit Distance search)",
    
    # Slide 14 (Future Advancements & Conclusion)
    "Greedy & Dynamic Programming (M6 — Fully Implemented)": "Greedy & Dynamic Programming (M6 — Fully Implemented)",
    "Real-Time Interview Routing": "Real-Time Travel Route Routing",
    "recruitment challenges": "tourism challenges",
    "Mobile Application": "Mobile App",
    "Real-Time Customer Routing": "Real-Time Itinerary Routing"
}

# Sort replacements by key length descending to prevent substring collisions
sorted_replacements = sorted(replacements.items(), key=lambda x: len(x[0]), reverse=True)

# Apply replacements to text frames
for idx, slide in enumerate(prs.slides):
    # Process text shapes
    for shape in slide.shapes:
        if shape.has_text_frame:
            for paragraph in shape.text_frame.paragraphs:
                # Specific project number replacement on slide 1
                if idx == 0 and paragraph.text.strip() == "8":
                    paragraph.text = "17"
                
                for k, v in sorted_replacements:
                    if k in paragraph.text:
                        paragraph.text = paragraph.text.replace(k, v)
        
        # Process tables
        if shape.has_table:
            table = shape.table
            for row in table.rows:
                for cell in row.cells:
                    for k, v in sorted_replacements:
                        if k in cell.text:
                            cell.text = cell.text.replace(k, v)

# Update file tree text explicitly on Slide 6 (Shape ID 37, 39, 41)
slide6 = prs.slides[5]
for shape in slide6.shapes:
    if shape.shape_id == 37: # File structure left
        shape.text_frame.text = (
            "TourPlan/\n"
            "├── start.bat\n"
            "├── data/\n"
            "│   ├── destinations.txt\n"
            "│   ├── bookings.txt\n"
            "│   ├── routes.txt\n"
            "│   ├── activities.txt\n"
            "│   └── analytics.txt"
        )
    elif shape.shape_id == 39: # File structure middle
        shape.text_frame.text = (
            "└── src/\n"
            "    ├── Main.java\n"
            "    ├── models/\n"
            "    │   ├── Destination.java\n"
            "    │   ├── Booking.java\n"
            "    │   ├── Route.java\n"
            "    │   ├── Activity.java\n"
            "    │   └── Customer.java\n"
            "    ├── trees/\n"
            "    │   ├── TreeStructures.java\n"
            "    │   └── MultiWayTrees.java"
        )
    elif shape.shape_id == 41: # File structure right
        shape.text_frame.text = (
            "    ├── graphs/\n"
            "    │   ├── GraphTraversals.java\n"
            "    │   └── ShortestPaths.java\n"
            "    ├── sorting/\n"
            "    │   └── SortingAlgorithms.java\n"
            "    └── algorithms/\n"
            "        └── GreedyDP.java"
        )

# Update tables with specific TourPlan inputs/outputs
# Slide 10 (index 9) - Tree Structures table
slide10 = prs.slides[9]
for shape in slide10.shapes:
    if shape.has_table:
        table = shape.table
        table.cell(1, 0).text = "Module: 1 → BST/AVL Trees → 1 (Insert Destination BST) → ID: 1"
        table.cell(1, 1).text = "BST Insert: Destination ID 1 (Bangalore) - Successful. Height: 3"
        table.cell(2, 0).text = "2 (Search Destination BST) → Destination ID: 1"
        table.cell(2, 1).text = "Found: Bangalore (India)"
        table.cell(3, 0).text = "2 (Search Destination BST) → Destination ID: 999"
        table.cell(3, 1).text = "[!] Destination ID 999 not found in BST."

# Slide 11 (index 10) - Shortest Paths table
slide11 = prs.slides[10]
for shape in slide11.shapes:
    if shape.has_table:
        table = shape.table
        table.cell(1, 0).text = "Module: 4 → Shortest Paths → 1 (Dijkstra) → Start: Bangalore → Target: New York"
        table.cell(1, 1).text = "Shortest Path: Bangalore ➔ Paris ➔ London ➔ New York. Total distance/time: 19 hrs."
        table.cell(2, 0).text = "2 (Bellman-Ford) → Start: Bangalore → Target: New York"
        table.cell(2, 1).text = "Path with Promotion: Bangalore ➔ Paris ➔ London ➔ New York. Total net cost (with discounts): Rs.92,000."

# Slide 12 (index 11) - Graphs & Sorting table
slide12 = prs.slides[11]
for shape in slide12.shapes:
    if shape.has_table:
        table = shape.table
        table.cell(1, 0).text = "Module: 3 → Graphs → 1 (BFS Hop Count) → Start: Bangalore → End: London"
        table.cell(1, 1).text = "BFS Path from Bangalore to London: Bangalore ➔ Paris ➔ London. Hop count: 2 hops."
        table.cell(2, 0).text = "Module: 5 → Sorting → 1 (Sorting Demo) → Sort Bookings by Price"
        table.cell(2, 1).text = "Sorted list of Bookings (Merge Sort):\nJohn Doe (Rs.15,000) ➔ Ian Black (Rs.18,000) ➔ Fiona Green (Rs.20,000)"

# Slide 13 (index 12) - Multiway Trees table
slide13 = prs.slides[12]
for shape in slide13.shapes:
    if shape.has_table:
        table = shape.table
        table.cell(1, 0).text = "Module: 2 → Multiway Trees → 2 (B+ Tree Range Query) → Price range: Rs.20,000 to Rs.35,000"
        table.cell(1, 1).text = "B+ Tree Range Query [20000 – 35000]:\n[Fiona Green @ Table Mountain Lodge (Rs.20000)], [David Beckham @ Colosseum View Rome (Rs.28000)], [Bob Johnson @ Shinjuku Ryokan Tokyo (Rs.30000)]"

# Explicitly replace conclusion text box on Slide 14 (index 13) Shape ID 7
slide14 = prs.slides[13]
for shape in slide14.shapes:
    if shape.shape_id == 7:
        shape.text_frame.text = (
            "Conclusion\n"
            "TourPlan successfully applies six DSA modules—Trees, Multiway Trees, Graphs, Shortest Paths, "
            "Sorting, and Greedy/DP—to real-world tourism challenges like destination profile indexing, "
            "travel routes, hotel bookings, and activity scheduling within a single cohesive Java CLI system. "
            "It bridges the gap between theoretical data structures and practical software, demonstrating "
            "that algorithms like AVL, Dijkstra, and Merge Sort directly solve real-world tourism and travel "
            "optimization challenges."
        )

# Save modified presentation
prs.save(output_path)
print("TourPlan PPT presentation successfully updated and generated.")
