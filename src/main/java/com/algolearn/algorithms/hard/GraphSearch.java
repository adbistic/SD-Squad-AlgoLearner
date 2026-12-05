package com.algolearn.algorithms.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * Breadth-first search (BFS) and depth-first search (DFS).
 * Both return the order in which vertices are visited.
 */
public final class GraphSearch {

    private GraphSearch() {
    }

    /** BFS uses a queue: visit all neighbours first, then their neighbours, layer by layer. */
    public static List<Integer> bfs(Graph graph, int start) {
        graph.checkVertex(start);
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

    /** DFS uses a stack: go as deep as possible along one path before backtracking. */
    public static List<Integer> dfs(Graph graph, int start) {
        graph.checkVertex(start);
        List<Integer> order = new ArrayList<>();
        boolean[] visited = new boolean[graph.size()];
        Deque<Integer> stack = new ArrayDeque<>();

        stack.push(start);
        while (!stack.isEmpty()) {
            int vertex = stack.pop();
            if (visited[vertex]) {
                continue;
            }
            visited[vertex] = true;
            order.add(vertex);
            // Push neighbours in reverse so the first neighbour is visited first.
            List<Graph.Edge> neighbours = graph.neighbours(vertex);
            for (int i = neighbours.size() - 1; i >= 0; i--) {
                int next = neighbours.get(i).to();
                if (!visited[next]) {
                    stack.push(next);
                }
            }
        }
        return order;
    }
}
