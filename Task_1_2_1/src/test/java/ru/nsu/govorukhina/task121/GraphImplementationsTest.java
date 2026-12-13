package ru.nsu.govorukhina.task121;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class GraphImplementationsTest {

    static Stream<Supplier<Graph<String>>> stringGraphFactories() {
        return Stream.of(
                AdjacencyListGraph::new,
                AdjacencyMatrixGraph::new,
                IncidenceMatrixGraph::new
        );
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void startsEmpty(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        assertEquals(0, graph.vertexCount());
        assertEquals(0, graph.edgeCount());
        assertTrue(graph.getVertices().isEmpty());
        assertTrue(graph.getEdges().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void addsAndRemovesVertices(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        graph.addVertex("A");
        graph.addVertex("A"); // idempotent
        graph.addVertex("B");
        graph.addVertex("C");
        assertEquals(3, graph.vertexCount());
        assertTrue(graph.hasVertex("B"));
        assertFalse(graph.hasVertex(null));

        // Removing middle vertex tests matrix compaction (swap/shift)
        graph.removeVertex("B");
        assertFalse(graph.hasVertex("B"));
        assertTrue(graph.hasVertex("A"));
        assertTrue(graph.hasVertex("C"));
        assertEquals(2, graph.vertexCount());

        // Removing missing vertex is a no-op
        graph.removeVertex("ghost");
        assertEquals(2, graph.vertexCount());
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void nullArgumentsThrowException(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        assertThrows(IllegalArgumentException.class, () -> graph.addVertex(null));
        assertThrows(IllegalArgumentException.class, () -> graph.removeVertex(null));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(null, "A"));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", null));
        assertThrows(IllegalArgumentException.class, () -> graph.removeEdge(null, "A"));
        assertThrows(IllegalArgumentException.class, () -> graph.removeEdge("A", null));
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void edgesOperationsAndSelfLoops(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        graph.addEdge("A", "B");
        graph.addEdge("A", "B"); // idempotent
        graph.addEdge("A", "A"); // self-loop (covers byte == 2 in IncidenceMatrix)
        graph.addEdge("B", "C");

        assertEquals(3, graph.vertexCount());
        assertEquals(3, graph.edgeCount());
        assertTrue(graph.hasEdge("A", "B"));
        assertTrue(graph.hasEdge("A", "A"));
        assertFalse(graph.hasEdge("B", "A"));
        assertFalse(graph.hasEdge(null, "A"));
        assertFalse(graph.hasEdge("A", null));

        assertEquals(List.of("A", "B"), graph.getNeighbors("A"));

        graph.removeEdge("A", "B");
        graph.removeEdge("A", "Z"); // missing edge
        graph.removeEdge("X", "Y"); // missing vertices
        assertFalse(graph.hasEdge("A", "B"));
        assertEquals(2, graph.edgeCount());
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void removeVertexRemovesAllIncidentEdges(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        graph.addEdge("A", "B");
        graph.addEdge("B", "C");
        graph.addEdge("C", "A");
        graph.addEdge("B", "B");

        graph.removeVertex("B");
        assertEquals(2, graph.vertexCount());
        assertEquals(1, graph.edgeCount());
        assertFalse(graph.hasEdge("A", "B"));
        assertFalse(graph.hasEdge("B", "C"));
        assertTrue(graph.hasEdge("C", "A"));
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void matrixExpansionWorksBeyondInitialCapacity(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        for (int i = 0; i < 15; i++) {
            graph.addEdge("V" + i, "V" + (i + 1));
        }
        assertEquals(16, graph.vertexCount());
        assertEquals(15, graph.edgeCount());
        assertTrue(graph.hasEdge("V14", "V15"));
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void neighborsSortingExceptionsAndImmutability(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        graph.addEdge("A", "D");
        graph.addEdge("A", "B");
        graph.addEdge("A", "C");
        graph.addVertex("Isolated");

        assertEquals(List.of("B", "C", "D"), graph.getNeighbors("A"));
        assertTrue(graph.getNeighbors("Isolated").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> graph.getNeighbors("Unknown"));

        assertThrows(UnsupportedOperationException.class, () -> graph.getVertices().add("X"));
        assertThrows(UnsupportedOperationException.class,
                () -> graph.getEdges().add(new Edge<>("X", "Y")));
    }

    @ParameterizedTest
    @MethodSource("stringGraphFactories")
    void clearAndIteratorWork(Supplier<Graph<String>> factory) {
        Graph<String> graph = factory.get();
        graph.addEdge("A", "B");
        graph.addVertex("C");

        Set<String> iterated = new HashSet<>();
        for (String v : graph) {
            iterated.add(v);
        }
        assertEquals(Set.of("A", "B", "C"), iterated);

        graph.clear();
        assertEquals(0, graph.vertexCount());
        assertEquals(0, graph.edgeCount());
    }

    @Test
    void worksWithIntegerAndCustomNonComparableTypes() {
        // Integer vertices
        Graph<Integer> intGraph = new AdjacencyMatrixGraph<>();
        intGraph.addEdge(10, 2);
        intGraph.addEdge(10, 5);
        assertEquals(List.of(2, 5), intGraph.getNeighbors(10));

        // Custom non-Comparable record with explicit Comparator and fallback comparator
        record Node(String id) {
            @Override
            public String toString() {
                return id;
            }
        }

        Graph<Node> customGraph = new IncidenceMatrixGraph<>(Comparator.comparing(Node::id));
        customGraph.addEdge(new Node("N2"), new Node("N1"));
        assertEquals("Graph{vertices=[N1, N2], edges=[N2->N1]}", customGraph.toString());

        // Non-comparable without explicit comparator (fallback to toString comparison)
        Graph<Node> fallbackGraph = new AdjacencyListGraph<>();
        fallbackGraph.addEdge(new Node("B"), new Node("A"));
        assertEquals("Graph{vertices=[A, B], edges=[B->A]}", fallbackGraph.toString());
    }

    @Test
    void crossRepresentationEqualityHashCodeAndToString() {
        Graph<String> listGraph = new AdjacencyListGraph<>();
        Graph<String> matrixGraph = new AdjacencyMatrixGraph<>();
        Graph<String> incidenceGraph = new IncidenceMatrixGraph<>();

        for (Graph<String> g : List.of(listGraph, matrixGraph, incidenceGraph)) {
            g.addEdge("B", "C");
            g.addEdge("A", "B");
        }

        assertEquals(listGraph, listGraph);
        assertEquals(listGraph, matrixGraph);
        assertEquals(matrixGraph, incidenceGraph);
        assertEquals(listGraph.hashCode(), matrixGraph.hashCode());
        assertEquals(matrixGraph.hashCode(), incidenceGraph.hashCode());
        assertEquals(listGraph.toString(), matrixGraph.toString());
        assertEquals("Graph{vertices=[A, B, C], edges=[A->B, B->C]}", incidenceGraph.toString());

        assertNotEquals(listGraph, null);
        assertNotEquals(listGraph, "Not a graph");

        incidenceGraph.addVertex("D");
        assertNotEquals(listGraph, incidenceGraph);
    }
}
