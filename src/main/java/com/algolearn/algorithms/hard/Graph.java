package com.algolearn.algorithms.hard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An undirected graph stored as an adjacency list. Vertices are numbered
 * 0 to {@code size() - 1}. Each edge has a weight (1 if not given).
 */
public final class Graph {

    /** A connection from one vertex to {@code to} with a non-negative {@code weight}. */
    public record Edge(int to, int weight) {
    }

    private final List<List<Edge>> adjacency;

    public Graph(int vertexCount) {
        if (vertexCount < 0) {
            throw new IllegalArgumentException("vertexCount must not be negative");
        }
        adjacency = new ArrayList<>(vertexCount);
        for (int i = 0; i < vertexCount; i++) {
            adjacency.add(new ArrayList<>());
        }
    }

    public int size() {
        return adjacency.size();
    }

    public void addEdge(int from, int to) {
        addEdge(from, to, 1);
    }

    public void addEdge(int from, int to, int weight) {
        checkVertex(from);
        checkVertex(to);
        if (weight < 0) {
            throw new IllegalArgumentException("Edge weights must not be negative");
        }
        adjacency.get(from).add(new Edge(to, weight));
        adjacency.get(to).add(new Edge(from, weight));
    }

    public List<Edge> neighbours(int vertex) {
        checkVertex(vertex);
        return Collections.unmodifiableList(adjacency.get(vertex));
    }

    void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= adjacency.size()) {
            throw new IndexOutOfBoundsException("No vertex " + vertex + " in a graph of size " + adjacency.size());
        }
    }
}
