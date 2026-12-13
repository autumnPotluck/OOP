package ru.nsu.govorukhina.task121;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Topological sort implementation using Kahn's algorithm (in-degree based).
 *
 * @param <V> the vertex type
 */
public final class KahnTopologicalSorter<V> implements TopologicalSorter<V> {

    @Override
    public List<V> sort(Graph<V> graph) {
        Objects.requireNonNull(graph, "Graph must not be null");
        Map<V, Integer> inDegree = new LinkedHashMap<>();
        for (V v : graph.getVertices()) {
            inDegree.put(v, 0);
        }
        for (Edge<V> edge : graph.getEdges()) {
            inDegree.merge(edge.to(), 1, Integer::sum);
        }

        Deque<V> queue = new ArrayDeque<>();
        for (Map.Entry<V, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.addLast(entry.getKey());
            }
        }

        List<V> result = new ArrayList<>(graph.vertexCount());
        while (!queue.isEmpty()) {
            V current = queue.removeFirst();
            result.add(current);
            for (V neighbor : graph.getNeighbors(current)) {
                int updated = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, updated);
                if (updated == 0) {
                    queue.addLast(neighbor);
                }
            }
        }

        if (result.size() != graph.vertexCount()) {
            throw new IllegalStateException("Graph contains a cycle; not sorted");
        }
        return List.copyOf(result);
    }
}
