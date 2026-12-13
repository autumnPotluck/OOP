package ru.nsu.govorukhina.task121;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class TopologicalSortTest {

    static Stream<TopologicalSorter<String>> sorters() {
        return Stream.of(
                new KahnTopologicalSorter<>(),
                new DfsTopologicalSorter<>()
        );
    }

    @ParameterizedTest
    @MethodSource("sorters")
    void sortsValidDagAcrossRepresentations(TopologicalSorter<String> sorter) {
        List<Graph<String>> graphs = List.of(
                new AdjacencyListGraph<>(),
                new AdjacencyMatrixGraph<>(),
                new IncidenceMatrixGraph<>()
        );

        for (Graph<String> graph : graphs) {
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("C", "D");
            graph.addVertex("E"); // disconnected vertex

            List<String> order = graph.topologicalSort(sorter);
            assertEquals(5, order.size());
            assertTrue(order.indexOf("A") < order.indexOf("B"));
            assertTrue(order.indexOf("A") < order.indexOf("C"));
            assertTrue(order.indexOf("B") < order.indexOf("D"));
            assertTrue(order.indexOf("C") < order.indexOf("D"));
        }
    }

    @ParameterizedTest
    @MethodSource("sorters")
    void sortsEmptyGraph(TopologicalSorter<String> sorter) {
        Graph<String> empty = new AdjacencyListGraph<>();
        assertTrue(empty.topologicalSort(sorter).isEmpty());
        assertTrue(empty.topologicalSort().isEmpty()); // default sorter
    }

    @ParameterizedTest
    @MethodSource("sorters")
    void throwsOnCycle(TopologicalSorter<String> sorter) {
        Graph<String> cyclic = new AdjacencyMatrixGraph<>();
        cyclic.addEdge("A", "B");
        cyclic.addEdge("B", "C");
        cyclic.addEdge("C", "A");

        assertThrows(IllegalStateException.class, () -> cyclic.topologicalSort(sorter));
    }

    @ParameterizedTest
    @MethodSource("sorters")
    void throwsOnSelfLoop(TopologicalSorter<String> sorter) {
        Graph<String> selfLoop = new IncidenceMatrixGraph<>();
        selfLoop.addEdge("A", "A");

        assertThrows(IllegalStateException.class, () -> selfLoop.topologicalSort(sorter));
    }
}
