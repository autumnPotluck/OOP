package ru.nsu.govorukhina.task121;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Topological sort implementation using Depth-First Search (Tarjan's algorithm).
 *
 * @param <V> the vertex type
 */
public final class DfsTopologicalSorter<V> implements TopologicalSorter<V> {

    private enum State { UNVISITED, VISITING, VISITED }

    @Override
    public List<V> sort(Graph<V> graph) {
        Objects.requireNonNull(graph, "Graph must not be null");
        Map<V, State> state = new HashMap<>();
        for (V v : graph.getVertices()) {
            state.put(v, State.UNVISITED);
        }

        List<V> order = new ArrayList<>(graph.vertexCount());
        for (V v : graph.getVertices()) {
            if (state.get(v) == State.UNVISITED) {
                dfs(v, graph, state, order);
            }
        }
        Collections.reverse(order);
        return List.copyOf(order);
    }

    private void dfs(V current, Graph<V> graph, Map<V, State> state, List<V> order) {
        state.put(current, State.VISITING);
        for (V neighbor : graph.getNeighbors(current)) {
            State neighborState = state.get(neighbor);
            if (neighborState == State.VISITING) {
                throw new IllegalStateException("Graph contains a cycle; not sorted");
            }
            if (neighborState == State.UNVISITED) {
                dfs(neighbor, graph, state, order);
            }
        }
        state.put(current, State.VISITED);
        order.add(current);
    }
}
