package com.algolearn.content;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.model.Question;
import com.algolearn.model.Visualization;

import java.util.List;

/**
 * Level 3, Hard: Real-World Algorithms. Lesson text comes from
 * docs/learning-material.md and the quiz from docs/quiz-questions.md.
 */
public final class HardLevel {

    private HardLevel() {
    }

    public static Level create() {
        return new Level(
                LevelId.HARD,
                "Real-World Algorithms",
                "The sort used in practice, and how maps and networks find paths with graph algorithms.",
                List.of(quickSort(), graphSearch(), dijkstra()),
                quiz());
    }

    private static Lesson quickSort() {
        return Lesson.named("Quick Sort")
                .summary("Partition around a pivot, then sort each side.")
                .explanation("""
                        Quick sort is a divide-and-conquer algorithm and one of the fastest sorts in \
                        practice. Java's Arrays.sort uses a version of it for numbers.
                        """)
                .steps("Pick a pivot (for example, the last element).",
                        "Partition: move smaller values to the pivot's left and bigger ones to its right. "
                                + "The pivot is now in its final position.",
                        "Quick sort the left part and the right part the same way.")
                .note("Good to know", "On average it's O(n log n). But if the pivot is always the smallest "
                        + "or biggest value (for example on already-sorted data), it slows down to O(n²). "
                        + "Real versions pick the pivot smartly (random, or median of three).")
                .realLife("Splitting a class into \"shorter than Ali\" and \"taller than Ali\", "
                        + "then repeating inside each group.")
                .code("""
                        static void sort(int[] a, int low, int high) {
                            if (low < high) {
                                int p = partition(a, low, high);
                                sort(a, low, p - 1);
                                sort(a, p + 1, high);
                            }
                        }

                        static int partition(int[] a, int low, int high) {
                            int pivot = a[high];
                            int i = low - 1;
                            for (int j = low; j < high; j++) {
                                if (a[j] < pivot) {
                                    i++;
                                    swap(a, i, j);
                                }
                            }
                            swap(a, i + 1, high);
                            return i + 1;   // pivot's final position
                        }
                        """)
                .complexity("O(n log n) average, O(n²) worst", "O(log n)")
                .visualization(Visualization.QUICK_SORT)
                .build();
    }

    private static Lesson graphSearch() {
        return Lesson.named("Graphs: BFS & DFS")
                .summary("Explore a network layer by layer (BFS) or path by path (DFS).")
                .explanation("""
                        A graph is a set of vertices (points) connected by edges (lines). Social networks, \
                        road maps and the web are graphs. We store a graph as an adjacency list: for each \
                        vertex, a list of its neighbours.

                        Breadth-first search (BFS) uses a queue (first in, first out):
                        """)
                .steps("Put the start vertex in the queue and mark it visited.",
                        "Take a vertex from the front of the queue.",
                        "Add its unvisited neighbours to the back and mark them visited.",
                        "Repeat until the queue is empty.")
                .note("Shortest path", "BFS visits vertices in order of distance, so it finds the shortest "
                        + "path when all edges count the same.")
                .note("Depth-first search (DFS)", "Uses a stack (last in, first out) or recursion. It follows "
                        + "one path as deep as possible before going back. Useful for mazes, detecting cycles "
                        + "and finding connected groups.")
                .realLife("BFS is finding \"friends of friends\" on Instagram; DFS is exploring a maze by "
                        + "following one corridor to its end.")
                .code("""
                        public static List<Integer> bfs(Graph graph, int start) {
                            List<Integer> order = new ArrayList<>();
                            boolean[] visited = new boolean[graph.size()];
                            Queue<Integer> queue = new ArrayDeque<>();

                            visited[start] = true;
                            queue.add(start);
                            while (!queue.isEmpty()) {
                                int vertex = queue.poll();
                                order.add(vertex);
                                for (Graph.Edge edge : graph.neighbours(vertex)) {
                                    if (!visited[edge.to()]) {
                                        visited[edge.to()] = true;
                                        queue.add(edge.to());
                                    }
                                }
                            }
                            return order;
                        }
                        """)
                .complexity("O(V + E)", "O(V)")
                .visualization(Visualization.GRAPH_SEARCH)
                .build();
    }

    private static Lesson dijkstra() {
        return Lesson.named("Dijkstra's Shortest Path")
                .summary("Find the cheapest route when roads have different lengths.")
                .explanation("""
                        BFS works when all edges are equal. On a real map, roads have different lengths \
                        (weights). Dijkstra's algorithm finds the shortest distance from a start point to \
                        every other point, as long as no weight is negative.
                        """)
                .steps("Start distance = 0; every other distance = infinity.",
                        "Put the start in a priority queue (always gives back the closest vertex).",
                        "Take out the closest vertex. For each neighbour, check whether going through this "
                                + "vertex is shorter than the best known distance. If yes, update it "
                                + "(\"relax the edge\") and add the neighbour to the queue.",
                        "Repeat until the queue is empty.")
                .note("Key idea (greedy)", "The closest unfinished vertex can never get closer, "
                        + "so its distance is final.")
                .note("Limitation", "It does not work with negative weights.")
                .realLife("Google Maps / GPS finding the fastest route.")
                .code("""
                        public static int[] shortestDistances(Graph graph, int start) {
                            int[] dist = new int[graph.size()];
                            Arrays.fill(dist, Integer.MAX_VALUE);
                            dist[start] = 0;

                            PriorityQueue<int[]> queue =
                                    new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
                            queue.add(new int[] {start, 0});

                            while (!queue.isEmpty()) {
                                int[] current = queue.poll();
                                int v = current[0];
                                if (current[1] > dist[v]) continue;   // outdated entry
                                for (Graph.Edge e : graph.neighbours(v)) {
                                    int candidate = dist[v] + e.weight();
                                    if (candidate < dist[e.to()]) {
                                        dist[e.to()] = candidate;
                                        queue.add(new int[] {e.to(), candidate});
                                    }
                                }
                            }
                            return dist;
                        }
                        """)
                .complexity("O((V + E) log V)", "O(V)")
                .visualization(Visualization.DIJKSTRA)
                .build();
    }

    private static List<Question> quiz() {
        return List.of(
                new Question("Pivot after partitioning",
                        "In quick sort, where is the pivot after partitioning?",
                        List.of("At the start of the array",
                                "At the end of the array",
                                "In its final sorted position",
                                "It is removed from the array"),
                        2,
                        "Everything smaller is on its left and everything bigger on its right, "
                                + "so the pivot is exactly where it belongs."),
                new Question("Quick sort worst case",
                        "When does quick sort (with the last element as pivot) hit its O(n²) worst case?",
                        List.of("On random data",
                                "On an already sorted array",
                                "When the array has an even length",
                                "Never"),
                        1,
                        "On sorted data the last element is always the largest, so each partition removes only one element."),
                new Question("Data structure behind BFS",
                        "Which data structure does breadth-first search (BFS) use?",
                        List.of("A stack", "A priority queue", "A hash map", "A queue"),
                        3,
                        "BFS processes vertices first in, first out, which is exactly what a queue does."),
                new Question("Dijkstra and negative weights",
                        "Why can't Dijkstra's algorithm handle negative edge weights?",
                        List.of("A finished vertex could later get a shorter path, breaking the greedy rule",
                                "Java ints cannot be negative",
                                "The priority queue would throw an exception",
                                "It can handle them fine"),
                        0,
                        "Dijkstra assumes the closest vertex's distance is final; a negative edge could make it shorter later."),
                new Question("Complexity of BFS",
                        "What is the time complexity of BFS on a graph with V vertices and E edges?",
                        List.of("O(V)", "O(E²)", "O(V + E)", "O(V × E)"),
                        2,
                        "Each vertex is visited once and each edge is checked once, so O(V + E)."));
    }
}
