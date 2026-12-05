package com.algolearn.algorithms;

import com.algolearn.algorithms.hard.Dijkstra;
import com.algolearn.algorithms.hard.Graph;
import com.algolearn.algorithms.hard.GraphSearch;
import com.algolearn.algorithms.hard.QuickSort;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HardAlgorithmsTest {

    @Test
    void quickSortMatchesJavaSortOnRandomData() {
        Random random = new Random(7);
        for (int round = 0; round < 50; round++) {
            int[] array = random.ints(random.nextInt(40), -50, 50).toArray();
            int[] expected = array.clone();
            Arrays.sort(expected);
            QuickSort.sort(array);
            assertArrayEquals(expected, array);
        }
    }

    @Test
    void quickSortHandlesAlreadySortedInput() {
        int[] array = {1, 2, 3, 4, 5, 6};
        QuickSort.sort(array);
        assertArrayEquals(new int[] {1, 2, 3, 4, 5, 6}, array);
    }

    /*
     *   0 --- 1 --- 3
     *   |     |
     *   2 --- 4     5 (not connected)
     */
    private Graph sampleGraph() {
        Graph graph = new Graph(6);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 3);
        graph.addEdge(1, 4);
        graph.addEdge(2, 4);
        return graph;
    }

    @Test
    void bfsVisitsLayerByLayer() {
        assertEquals(List.of(0, 1, 2, 3, 4), GraphSearch.bfs(sampleGraph(), 0));
    }

    @Test
    void dfsGoesDeepFirst() {
        assertEquals(List.of(0, 1, 3, 4, 2), GraphSearch.dfs(sampleGraph(), 0));
    }

    @Test
    void dijkstraFindsShortestWeightedDistances() {
        Graph graph = new Graph(5);
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 2, 1);
        graph.addEdge(2, 1, 2);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 3, 5);

        int[] distances = Dijkstra.shortestDistances(graph, 0);

        assertArrayEquals(new int[] {0, 3, 1, 4, Dijkstra.UNREACHABLE}, distances);
    }

    @Test
    void graphRejectsNegativeWeightsAndBadVertices() {
        Graph graph = new Graph(2);
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(0, 1, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(0, 5));
    }
}
