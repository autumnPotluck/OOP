package ru.nsu.govorukhina.task121;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A Graph in an adjacency list: a map from each vertex to the set of its successors.
 */
public final class AdjacencyListGraph<V> extends AbstractGraph<V> {

    private final Map<V, Set<V>> adjacency = new LinkedHashMap<>();

    /**
     * Creates an empty adjacency-list graph.
     */
    public AdjacencyListGraph() {
        super();
    }

    /**
     * Initializes a graph with a sorting rule.
     */
    public AdjacencyListGraph(Comparator<V> comparator) {
        super(comparator);
    }

    @Override
    protected void doAddVertex(V vertex) {
        adjacency.putIfAbsent(vertex, new LinkedHashSet<>());
    }

    @Override
    protected void doRemoveVertex(V vertex) {
        adjacency.remove(vertex);
        for (Set<V> neighbors : adjacency.values()) {
            neighbors.remove(vertex);
        }
    }

    @Override
    protected void doAddEdge(V from, V to) {
        doAddVertex(from);
        doAddVertex(to);
        adjacency.get(from).add(to);
    }

    @Override
    protected void doRemoveEdge(V from, V to) {
        Set<V> neighbors = adjacency.get(from);
        if (neighbors != null) {
            neighbors.remove(to);
        }
    }

    @Override
    public List<V> getNeighbors(V vertex) {
        Set<V> neighbors = adjacency.get(vertex);
        if (neighbors == null) {
            throw new IllegalArgumentException("No such vertex: " + vertex);
        }
        List<V> sorted = new ArrayList<>(neighbors);
        sorted.sort(getVertexComparator());
        return List.copyOf(sorted);
    }

    @Override
    public Set<V> getVertices() {
        return Set.copyOf(adjacency.keySet());
    }

    @Override
    public Set<Edge<V>> getEdges() {
        Set<Edge<V>> edges = new LinkedHashSet<>();
        for (Map.Entry<V, Set<V>> entry : adjacency.entrySet()) {
            V from = entry.getKey();
            for (V to : entry.getValue()) {
                edges.add(new Edge(from, to));
            }
        }
        return Set.copyOf(edges);
    }

    @Override
    public int vertexCount() {
        return adjacency.size();
    }

    @Override
    public int edgeCount() {
        int total = 0;
        for (Set<V> neighbors : adjacency.values()) {
            total += neighbors.size();
        }
        return total;
    }

    @Override
    public void clear() {
        adjacency.clear();
    }
}