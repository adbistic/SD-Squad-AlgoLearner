package com.algolearn.visualizer;

import com.algolearn.algorithms.hard.Graph;

/**
 * The small "map" the graph visualizer explores: 7 places (A to G) and the
 * roads between them. The numbers on the roads are their lengths, used by Dijkstra.
 */
final class SampleGraph {

    /** Where each vertex is drawn, as fractions of the drawing area (x, y). */
    static final double[][] POSITIONS = {
            {0.06, 0.50}, // A
            {0.28, 0.14}, // B
            {0.28, 0.86}, // C
            {0.52, 0.50}, // D
            {0.74, 0.14}, // E
            {0.74, 0.86}, // F
            {0.94, 0.50}, // G
    };

    /** Each road: {from, to, length}. */
    static final int[][] ROADS = {
            {0, 1, 4}, {0, 2, 2}, {1, 3, 5}, {2, 3, 8}, {1, 4, 10},
            {2, 5, 10}, {3, 4, 2}, {3, 5, 6}, {4, 6, 3}, {5, 6, 1},
    };

    private SampleGraph() {
    }

    static Graph create() {
        Graph graph = new Graph(POSITIONS.length);
        for (int[] road : ROADS) {
            graph.addEdge(road[0], road[1], road[2]);
        }
        return graph;
    }
}
