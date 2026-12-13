package ru.nsu.govorukhina.task121;

import java.util.List;

/**
 * Strategy interface for topological sorting of a directed acyclic graph.
 *
 * @param <V> the vertex type
 */
@FunctionalInterface
public interface TopologicalSorter<V> {

    /**
     * Returns vertices in topological order.
     *
     * @param graph the graph to sort
     * @return an immutable list of vertices in topological order
     * @throws IllegalStateException if the graph contains a cycle
     */
    List<V> sort(Graph<V> graph);
}
