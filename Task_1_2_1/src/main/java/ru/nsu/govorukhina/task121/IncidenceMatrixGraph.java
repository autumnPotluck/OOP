package ru.nsu.govorukhina.task121;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Graph representation using an incidence matrix (vertices x edges).
 * Matrix values: 1 (source), -1 (target), 2 (self-loop), 0 (not incident).
 *
 * @param <V> the vertex type
 */
public final class IncidenceMatrixGraph<V> extends AbstractGraph<V> {

    private final Map<V, Integer> vertexToIndex = new LinkedHashMap<>();
    private final List<V> indexToVertex = new ArrayList<>();
    private final List<Edge<V>> edgeList = new ArrayList<>();
    private final List<List<Byte>> matrix = new ArrayList<>();

    public IncidenceMatrixGraph() {
        super();
    }

    public IncidenceMatrixGraph(Comparator<V> comparator) {
        super(comparator);
    }

    @Override
    protected void doAddVertex(V vertex) {
        if (vertexToIndex.containsKey(vertex)) {
            return;
        }
        int idx = indexToVertex.size();
        vertexToIndex.put(vertex, idx);
        indexToVertex.add(vertex);

        List<Byte> row = new ArrayList<>(edgeList.size());
        for (int e = 0; e < edgeList.size(); e++) {
            row.add((byte) 0);
        }
        matrix.add(row);
    }

    @Override
    protected void doRemoveVertex(V vertex) {
        Integer vertexIndexObj = vertexToIndex.get(vertex);
        if (vertexIndexObj == null) {
            return;
        }
        int vertexIndex = vertexIndexObj;

        for (int e = edgeList.size() - 1; e >= 0; e--) {
            if (matrix.get(vertexIndex).get(e) != 0) {
                removeEdgeColumn(e);
            }
        }

        vertexToIndex.remove(vertex);
        indexToVertex.remove(vertexIndex);
        matrix.remove(vertexIndex);
        for (int i = vertexIndex; i < indexToVertex.size(); i++) {
            vertexToIndex.put(indexToVertex.get(i), i);
        }
    }

    @Override
    protected void doAddEdge(V from, V to) {
        doAddVertex(from);
        doAddVertex(to);
        Edge<V> newEdge = new Edge<>(from, to);
        if (edgeList.contains(newEdge)) {
            return;
        }

        int fromIndex = vertexToIndex.get(from);
        int toIndex = vertexToIndex.get(to);
        edgeList.add(newEdge);

        for (int r = 0; r < indexToVertex.size(); r++) {
            if (r == fromIndex && r == toIndex) {
                matrix.get(r).add((byte) 2);
            } else if (r == fromIndex) {
                matrix.get(r).add((byte) 1);
            } else if (r == toIndex) {
                matrix.get(r).add((byte) -1);
            } else {
                matrix.get(r).add((byte) 0);
            }
        }
    }

    @Override
    protected void doRemoveEdge(V from, V to) {
        int edgeIndex = edgeList.indexOf(new Edge<>(from, to));
        if (edgeIndex != -1) {
            removeEdgeColumn(edgeIndex);
        }
    }

    private void removeEdgeColumn(int edgeIndex) {
        edgeList.remove(edgeIndex);
        for (List<Byte> row : matrix) {
            row.remove(edgeIndex);
        }
    }

    @Override
    public List<V> getNeighbors(V vertex) {
        Integer sourceIndex = vertexToIndex.get(vertex);
        if (sourceIndex == null) {
            throw new IllegalArgumentException("No such vertex: " + vertex);
        }
        List<V> neighbors = new ArrayList<>();
        List<Byte> sourceRow = matrix.get(sourceIndex);
        for (int e = 0; e < edgeList.size(); e++) {
            byte val = sourceRow.get(e);
            if (val == 2) {
                neighbors.add(vertex);
            } else if (val == 1) {
                for (int r = 0; r < indexToVertex.size(); r++) {
                    if (matrix.get(r).get(e) == -1) {
                        neighbors.add(indexToVertex.get(r));
                        break;
                    }
                }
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
        return Set.copyOf(new LinkedHashSet<>(edgeList));
    }

    @Override
    public int vertexCount() {
        return indexToVertex.size();
    }

    @Override
    public int edgeCount() {
        return edgeList.size();
    }

    @Override
    public void clear() {
        vertexToIndex.clear();
        indexToVertex.clear();
        edgeList.clear();
        matrix.clear();
    }
}
