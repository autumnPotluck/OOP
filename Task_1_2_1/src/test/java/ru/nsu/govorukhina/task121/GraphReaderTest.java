package ru.nsu.govorukhina.task121;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GraphReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void readsStringGraphAndSkipsComments() throws IOException {
        Path file = write("graph.txt", List.of(
                "# Comment",
                "",
                "  v   A  ",
                "E A B",
                "e B C"));
        Graph<String> graph = Graph.read(file);
        assertEquals(3, graph.vertexCount());
        assertEquals(2, graph.edgeCount());
        assertTrue(graph.hasEdge("A", "B"));
        assertTrue(graph.hasEdge("B", "C"));
    }

    @Test
    void readsIntegerGraphWithCustomFactoryAndParser() throws IOException {
        Path file = write("int-graph.txt", List.of(
                "V 10",
                "E 10 20",
                "E 20 30"));
        AdjacencyMatrixGraph<Integer> graph = GraphReader.read(
                file,
                AdjacencyMatrixGraph::new,
                Integer::parseInt);

        assertEquals(3, graph.vertexCount());
        assertTrue(graph.hasEdge(10, 20));
        assertTrue(graph.hasEdge(20, 30));
    }

    @Test
    void readsWithStringFactoryOverload() throws IOException {
        Path file = write("inc-graph.txt", List.of("E X Y"));
        IncidenceMatrixGraph<String> graph = GraphReader.read(file, IncidenceMatrixGraph::new);
        assertTrue(graph.hasEdge("X", "Y"));
    }

    @Test
    void throwsOnMalformedInput() throws IOException {
        Path badCmd = write("bad1.txt", List.of("Z A"));
        assertThrows(IllegalArgumentException.class, () -> GraphReader.read(badCmd));

        Path badV = write("bad2.txt", List.of("V A B"));
        assertThrows(IllegalArgumentException.class, () -> GraphReader.read(badV));

        Path badE = write("bad3.txt", List.of("E A"));
        assertThrows(IllegalArgumentException.class, () -> GraphReader.read(badE));

        Path badInt = write("bad4.txt", List.of("V not_a_number"));
        assertThrows(IllegalArgumentException.class,
                () -> GraphReader.read(badInt, AdjacencyListGraph::new, Integer::parseInt));
    }

    private Path write(String name, List<String> lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }
}
