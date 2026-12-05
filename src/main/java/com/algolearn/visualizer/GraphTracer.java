package com.algolearn.visualizer;

import com.algolearn.algorithms.hard.Graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Runs BFS, DFS or Dijkstra on a graph and records every step, so the graph
 * visualizer can replay the search as an animation.
 */
public final class GraphTracer {

    /** The three searches the graph visualizer can show. */
    public enum Mode {
        BFS("Breadth-first search (BFS)", "Queue"),
        DFS("Depth-first search (DFS)", "Stack"),
        DIJKSTRA("Dijkstra's shortest path", "Priority queue");

        private final String displayName;
        private final String containerName;

        Mode(String displayName, String containerName) {
            this.displayName = displayName;
            this.containerName = containerName;
        }

        public String displayName() {
            return displayName;
        }

        /** The data structure the search keeps its waiting vertices in. */
        public String containerName() {
            return containerName;
        }
    }

    /**
     * One frame of the animation.
     *
     * @param current     the vertex being processed, or -1
     * @param edgeFrom    start of the highlighted edge, or -1
     * @param edgeTo      end of the highlighted edge, or -1
     * @param done        vertices that are finished (visited, or final distance known)
     * @param waiting     vertices in the queue / stack / priority queue, in order
     * @param order       the order in which vertices were finished so far
     * @param distances   best known distances (Dijkstra only, otherwise null)
     * @param description what is happening, in words
     */
    public record Step(int current, int edgeFrom, int edgeTo, boolean[] done, List<Integer> waiting,
                       List<Integer> order, int[] distances, String description) {
    }

    private final Graph graph;
    private final List<Step> steps = new ArrayList<>();
    private final boolean[] done;
    private final List<Integer> order = new ArrayList<>();
    private List<Integer> waiting = List.of();
    private int[] distances;

    private GraphTracer(Graph graph) {
        this.graph = graph;
        this.done = new boolean[graph.size()];
    }

    public static List<Step> trace(Mode mode, Graph graph, int start) {
        GraphTracer tracer = new GraphTracer(graph);
        switch (mode) {
            case BFS -> tracer.bfs(start);
            case DFS -> tracer.dfs(start);
            case DIJKSTRA -> tracer.dijkstra(start);
        }
        return tracer.steps;
    }

    /** "A", "B", "C"... for vertex 0, 1, 2... */
    public static String name(int vertex) {
        return String.valueOf((char) ('A' + vertex));
    }

    private void record(int current, int edgeFrom, int edgeTo, String description) {
        steps.add(new Step(current, edgeFrom, edgeTo, done.clone(), List.copyOf(waiting), List.copyOf(order),
                distances == null ? null : distances.clone(), description));
    }

    private void bfs(int start) {
        boolean[] seen = new boolean[graph.size()];
        Deque<Integer> queue = new ArrayDeque<>();
        seen[start] = true;
        queue.add(start);
        waiting = new ArrayList<>(queue);
        record(-1, -1, -1, "Put " + name(start) + " in the queue and mark it as seen.");
        while (!queue.isEmpty()) {
            int vertex = queue.poll();
            done[vertex] = true;
            order.add(vertex);
            waiting = new ArrayList<>(queue);
            record(vertex, -1, -1, "Take " + name(vertex) + " from the front of the queue and visit it.");
            for (Graph.Edge edge : graph.neighbours(vertex)) {
                int next = edge.to();
                if (!seen[next]) {
                    seen[next] = true;
                    queue.add(next);
                    waiting = new ArrayList<>(queue);
                    record(vertex, vertex, next, name(next) + " is new: add it to the back of the queue.");
                }
            }
        }
        record(-1, -1, -1, "The queue is empty. BFS visited every vertex, layer by layer.");
    }

    private void dfs(int start) {
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(start);
        waiting = new ArrayList<>(stack);
        record(-1, -1, -1, "Push " + name(start) + " onto the stack.");
        while (!stack.isEmpty()) {
            int vertex = stack.pop();
            waiting = new ArrayList<>(stack);
            if (done[vertex]) {
                record(vertex, -1, -1, name(vertex) + " was already visited, so skip it.");
                continue;
            }
            done[vertex] = true;
            order.add(vertex);
            record(vertex, -1, -1, "Pop " + name(vertex) + " from the top of the stack and visit it.");
            List<Graph.Edge> neighbours = graph.neighbours(vertex);
            List<String> pushed = new ArrayList<>();
            for (int i = neighbours.size() - 1; i >= 0; i--) {
                int next = neighbours.get(i).to();
                if (!done[next]) {
                    stack.push(next);
                    pushed.add(0, name(next));
                }
            }
            if (!pushed.isEmpty()) {
                waiting = new ArrayList<>(stack);
                record(vertex, -1, -1, "Push its unvisited neighbours " + String.join(", ", pushed)
                        + ". The first one is on top, so DFS goes deeper there next.");
            }
        }
        record(-1, -1, -1, "The stack is empty. DFS went as deep as possible before going back.");
    }

    private void dijkstra(int start) {
        distances = new int[graph.size()];
        Arrays.fill(distances, Integer.MAX_VALUE);
        distances[start] = 0;
        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> a[1] != b[1]
                ? Integer.compare(a[1], b[1]) : Integer.compare(a[0], b[0]));
        queue.add(new int[] {start, 0});
        waiting = queueOrder(queue);
        record(-1, -1, -1, "Start: " + name(start) + " has distance 0, every other vertex ∞.");
        while (!queue.isEmpty()) {
            int[] entry = queue.poll();
            int vertex = entry[0];
            waiting = queueOrder(queue);
            if (done[vertex]) {
                record(vertex, -1, -1, "An old entry for " + name(vertex) + ": we already have a shorter path.");
                continue;
            }
            done[vertex] = true;
            order.add(vertex);
            record(vertex, -1, -1, name(vertex) + " is the closest (" + distances[vertex]
                    + "), so its distance is final.");
            for (Graph.Edge edge : graph.neighbours(vertex)) {
                int next = edge.to();
                if (done[next]) {
                    continue;
                }
                int candidate = distances[vertex] + edge.weight();
                String route = "Through " + name(vertex) + ", " + name(next) + " costs "
                        + distances[vertex] + " + " + edge.weight() + " = " + candidate;
                if (candidate < distances[next]) {
                    String old = distances[next] == Integer.MAX_VALUE ? "∞" : Integer.toString(distances[next]);
                    distances[next] = candidate;
                    queue.add(new int[] {next, candidate});
                    waiting = queueOrder(queue);
                    record(vertex, vertex, next, route + ", better than " + old + ": update it.");
                } else {
                    record(vertex, vertex, next, route + ", not better than " + distances[next] + ": keep it.");
                }
            }
        }
        record(-1, -1, -1, "Done! Every distance is now the shortest path from " + name(start) + ".");
    }

    private static List<Integer> queueOrder(PriorityQueue<int[]> queue) {
        PriorityQueue<int[]> copy = new PriorityQueue<>(queue);
        List<Integer> result = new ArrayList<>();
        while (!copy.isEmpty()) {
            result.add(copy.poll()[0]);
        }
        return result;
    }
}
