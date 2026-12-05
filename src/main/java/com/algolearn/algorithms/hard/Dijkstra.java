package com.algolearn.algorithms.hard;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * Dijkstra's algorithm: shortest distance from one start vertex to every
 * other vertex in a graph with non-negative edge weights.
 */
public final class Dijkstra {

    /** Distance reported for vertices that cannot be reached from the start. */
    public static final int UNREACHABLE = Integer.MAX_VALUE;

    private Dijkstra() {
    }

    public static int[] shortestDistances(Graph graph, int start) {
        graph.checkVertex(start);
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, UNREACHABLE);
        distance[start] = 0;

        // Each entry is {vertex, distance}; the closest vertex comes out first.
        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
        queue.add(new int[] {start, 0});

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int vertex = current[0];
            if (current[1] > distance[vertex]) {
                continue; // An outdated entry: we already found a shorter path.
            }
            for (Graph.Edge edge : graph.neighbours(vertex)) {
                int newDistance = distance[vertex] + edge.weight();
                if (newDistance < distance[edge.to()]) {
                    distance[edge.to()] = newDistance;
                    queue.add(new int[] {edge.to(), newDistance});
                }
            }
        }
        return distance;
    }
}
