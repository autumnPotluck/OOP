package ru.nsu.govorukhina.task121;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implements the behavior of Graph representation.
 *
 * @param <V> the vertex type
 */
public abstract class AbstractGraph<V> implements Graph<V> {

    private final Comparator<V> vertexComparator;

    protected AbstractGraph() {
        this(naturalOrderComparator());
    }

    protected AbstractGraph(Comparator<V> vertexComparator) {
        this.vertexComparator = Objects.requireNonNull(vertexComparator,
                "Comparator must not be null");
    }

    @SuppressWarnings("unchecked")
    private static <V> Comparator<V> naturalOrderComparator() {
        return (a, b) -> {
            if (a instanceof Comparable<?> comp) {
                return ((Comparable<V>) comp).compareTo(b);
            }
            return a.toString().compareTo(b.toString());
        };
    }

    protected Comparator<V> getVertexComparator() {
        return vertexComparator;
    }

    protected Comparator<Edge<V>> getEdgeComparator() {
        return Comparator.comparing(Edge<V>::from, vertexComparator)
                .thenComparing(Edge<V>::to, vertexComparator);
    }

    /**
     * Adds a vertex to the graph.
     *
     * @param vertex the vertex to add
     * @throws IllegalArgumentException if vertex is null
     */
    @Override
    public final void addVertex(V vertex) {
        requireNonNull(vertex);
        doAddVertex(vertex);
    }

    /**
     * Removes a vertex and every edge incident to it.
     *
     * @param vertex the vertex to remove
     */
    @Override
    public final void removeVertex(V vertex) {
        requireNonNull(vertex);
        doRemoveVertex(vertex);
    }

    /**
     * Adds a directed edge, adds missing endpoints.
     *
     * @param from the source vertex
     * @param to the target vertex
     * @throws IllegalArgumentException if either endpoint is null
     */
    @Override
    public final void addEdge(V from, V to) {
        requireNonNull(from);
        requireNonNull(to);
        doAddEdge(from, to);
    }

    /**
     * Removes the directed edge.
     *
     * @param from the source vertex
     * @param to the target vertex
     */
    @Override
    public final void removeEdge(V from, V to) {
        requireNonNull(from);
        requireNonNull(to);
        doRemoveEdge(from, to);
    }

    /**
     * Returns whether the given vertex exists.
     *
     * @param vertex the vertex to test
     * @return {@code true} if the vertex exists
     */
    @Override
    public boolean hasVertex(V vertex) {
        return vertex != null && getVertices().contains(vertex);
    }

    /**
     * Returns whether the given directed edge exists.
     *
     * @param from the source vertex
     * @param to the target vertex
     * @return {@code true} if the edge exists
     */
    @Override
    public boolean hasEdge(V from, V to) {
        return from != null && to != null && getEdges().contains(new Edge<>(from, to));
    }

    /**
     * Compares this graph with another by their vertices and edges, ignoring the internal
     * representation.
     *
     * @param obj the object to compare with
     * @return {@code true} if both graphs contain the same vertices and edges
     */
    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Graph<?> other)) {
            return false;
        }
        return getVertices().equals(other.getVertices())
                && getEdges().equals(other.getEdges());
    }

    @Override
    public final int hashCode() {
        return 31 * getVertices().hashCode() + getEdges().hashCode();
    }

    @Override
    public final String toString() {
        List<V> sortedVertices = getVertices().stream()
                .sorted(vertexComparator)
                .toList();
        String verticesStr = sortedVertices.stream()
                .map(Object::toString)
                .collect(Collectors.joining(", "));
        String edgesStr = getEdges().stream()
                .sorted(getEdgeComparator())
                .map(Edge::toString)
                .collect(Collectors.joining(", "));
        return "Graph{vertices=[" + verticesStr + "], edges=[" + edgesStr + "]}";
    }

    private static void requireNonNull(Object vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex name must not be null");
        }
    }

    /**
     * Adds a vertex that is known to be non-null and not yet present.
     *
     * @param vertex the vertex to add
     */
    protected abstract void doAddVertex(V vertex);

    /**
     * Removes a vertex that is known to be non-null.
     *
     * @param vertex the vertex to remove
     */
    protected abstract void doRemoveVertex(V vertex);

    /**
     * Adds a directed edge whose endpoints are known to be non-null.
     *
     * @param from the source vertex
     * @param to the target vertex
     */
    protected abstract void doAddEdge(V from, V to);

    /**
     * Removes a directed edge whose endpoints are known to be non-null.
     *
     * @param from the source vertex
     * @param to the target vertex
     */
    protected abstract void doRemoveEdge(V from, V to);
}