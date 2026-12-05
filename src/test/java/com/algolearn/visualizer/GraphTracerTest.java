package com.algolearn.visualizer;

import com.algolearn.algorithms.hard.Dijkstra;
import com.algolearn.algorithms.hard.Graph;
import com.algolearn.algorithms.hard.GraphSearch;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphTracerTest {

    private final Graph graph = SampleGraph.create();

    private static GraphTracer.Step last(List<GraphTracer.Step> steps) {
        return steps.get(steps.size() - 1);
    }

    @Test
    void bfsAnimationVisitsInTheSameOrderAsBfs() {
        List<GraphTracer.Step> steps = GraphTracer.trace(GraphTracer.Mode.BFS, graph, 0);
        assertEquals(GraphSearch.bfs(graph, 0), last(steps).order());
        assertTrue(last(steps).waiting().isEmpty(), "the queue is empty at the end");
    }

    @Test
    void dfsAnimationVisitsInTheSameOrderAsDfs() {
        List<GraphTracer.Step> steps = GraphTracer.trace(GraphTracer.Mode.DFS, graph, 0);
        assertEquals(GraphSearch.dfs(graph, 0), last(steps).order());
    }

    @Test
    void dijkstraAnimationEndsWithTheShortestDistances() {
        List<GraphTracer.Step> steps = GraphTracer.trace(GraphTracer.Mode.DIJKSTRA, graph, 0);
        assertArrayEquals(Dijkstra.shortestDistances(graph, 0), last(steps).distances());
        assertArrayEquals(new int[] {0, 4, 2, 9, 11, 12, 13}, last(steps).distances());
    }

    @Test
    void verticesAreNamedWithLetters() {
        assertEquals("A", GraphTracer.name(0));
        assertEquals("G", GraphTracer.name(6));
    }
}
