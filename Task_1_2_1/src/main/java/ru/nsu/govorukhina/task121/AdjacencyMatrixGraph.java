package ru.nsu.govorukhina.task121;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Graph representation using an adjacency matrix.
 *
 * @param <V> the vertex type
 */
public final class AdjacencyMatrixGraph<V> extends AbstractGraph<V> {

    private static final int INITIAL_CAPACITY = 8;

    private final Map<V, Integer> vertexToIndex = new LinkedHashMap<>();
    private final List<V> indexToVertex = new ArrayList<>();
    private boolean[][] matrix = new boolean[INITIAL_CAPACITY][INITIAL_CAPACITY];
    private int edges = 0;

    public AdjacencyMatrixGraph() {
        super();
    }

    public AdjacencyMatrixGraph(Comparator<V> comparator) {
        super(comparator);
    }

    @Override
    protected void doAddVertex(V vertex) {
        if (vertexToIndex.containsKey(vertex)) {
            return;
        }
        int idx = indexToVertex.size();
        ensureCapacity(idx + 1);
        vertexToIndex.put(vertex, idx);
        indexToVertex.add(vertex);
    }

    @Override
    protected void doRemoveVertex(V vertex) {
        Integer idxObj = vertexToIndex.remove(vertex);
        if (idxObj == null) {
            return;
        }
        int idx = idxObj;
        int lastIdx = indexToVertex.size() - 1;

        for (int i = 0; i <= lastIdx; i++) {
            if (matrix[idx][i]) {
                edges--;
            }
            if (i != idx && matrix[i][idx]) {
                edges--;
            }
        }

        if (idx != lastIdx) {
            V lastVertex = indexToVertex.get(lastIdx);
            indexToVertex.set(idx, lastVertex);
            vertexToIndex.put(lastVertex, idx);

            for (int i = 0; i <= lastIdx; i++) {
                matrix[idx][i] = matrix[lastIdx][i];
                matrix[i][idx] = matrix[i][lastIdx];
            }
            matrix[idx][idx] = matrix[lastIdx][lastIdx];
        }

        for (int i = 0; i <= lastIdx; i++) {
            matrix[lastIdx][i] = false;
            matrix[i][lastIdx] = false;
        }
        indexToVertex.remove(lastIdx);
    }

    @Override
    protected void doAddEdge(V from, V to) {
        doAddVertex(from);
        doAddVertex(to);
        int u = vertexToIndex.get(from);
        int v = vertexToIndex.get(to);
        if (!matrix[u][v]) {
            matrix[u][v] = true;
            edges++;
        }
    }

    @Override
    protected void doRemoveEdge(V from, V to) {
        Integer u = vertexToIndex.get(from);
        Integer v = vertexToIndex.get(to);
        if (u != null && v != null && matrix[u][v]) {
            matrix[u][v] = false;
            edges--;
        }
    }

    @Override
    public List<V> getNeighbors(V vertex) {
        Integer u = vertexToIndex.get(vertex);
        if (u == null) {
            throw new IllegalArgumentException("No such vertex: " + vertex);
        }
        List<V> neighbors = new ArrayList<>();
        for (int v = 0; v < indexToVertex.size(); v++) {
            if (matrix[u][v]) {
                neighbors.add(indexToVertex.get(v));
            }
        }
        neighbors.sort(getVertexComparator());
        return List.copyOf(neighbors);
    }

    @Override
    public Set<V> getVertices() {
        return Set.copyOf(indexToVertex);
    }

    @Override
    public Set<Edge<V>> getEdges() {
        Set<Edge<V>> result = new LinkedHashSet<>();
        int n = indexToVertex.size();
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (matrix[u][v]) {
                    result.add(new Edge<>(indexToVertex.get(u), indexToVertex.get(v)));
                }
            }
        }
        return Set.copyOf(result);
    }

    @Override
    public boolean hasEdge(V from, V to) {
        Integer u = vertexToIndex.get(from);
        Integer v = vertexToIndex.get(to);
        return u != null && v != null && matrix[u][v];
    }

    @Override
    public int vertexCount() {
        return indexToVertex.size();
    }

    @Override
    public int edgeCount() {
        return edges;
    }

    @Override
    public void clear() {
        vertexToIndex.clear();
        indexToVertex.clear();
        matrix = new boolean[INITIAL_CAPACITY][INITIAL_CAPACITY];
        edges = 0;
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= matrix.length) {
            return;
        }
        int newCap = Math.max(matrix.length * 2, minCapacity);
        boolean[][] newMatrix = new boolean[newCap][newCap];
        for (int i = 0; i < indexToVertex.size(); i++) {
            System.arraycopy(matrix[i], 0, newMatrix[i], 0, indexToVertex.size());
        }
        matrix = newMatrix;
    }
}
