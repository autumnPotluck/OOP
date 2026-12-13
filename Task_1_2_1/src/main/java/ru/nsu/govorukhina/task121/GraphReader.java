package ru.nsu.govorukhina.task121;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Reads a graph from a text file.
 * Blank lines and lines starting with # are ignored.
 * Every line is one of,
 * V name - declares a vertex.
 * E from to - declares a directed edge, missing endpoints are added.
 * Commands are case-insensitive. Extra whitespace between tokens is allowed.
 */
public final class GraphReader {

    private GraphReader() {
    }

    /**
     * Reads a graph from the given file into a new AdjacencyListGraph.
     *
     * @param path the file to read
     * @return the graph described by the file
     * @throws IOException if the file cannot be read
     * @throws IllegalArgumentException if the file is malformed
     */
    public static Graph<String> read(Path path) throws IOException {
        return read(path, AdjacencyListGraph::new, Function.identity());
    }

    public static <G extends Graph<String>> G read(Path path,
                                                   Supplier<G> factory) throws IOException {
        return read(path, factory, Function.identity());
    }

    /**
     * Reads a graph from the given file into a graph produced by factory.
     *
     * @param path the file to read
     * @param factory supplies an empty graph instance of the desired representation
     * @param vertexParser converts a string token into a vertex of type V
     * @param <V> the vertex type
     * @param <G> the graph implementation type
     * @return populated graph
     */
    public static <V, G extends Graph<V>> G read(
            Path path,
            Supplier<G> factory,
            Function<String, V> vertexParser) throws IOException {
        G graph = factory.get();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                process(line, lineNumber, graph, vertexParser);
            }
        }
        return graph;
    }

    private static <V> void process(
            String line, int lineNumber, Graph<V> graph, Function<String, V> vertexParser) {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#")) {
            return;
        }
        String[] parts = trimmed.split("\\s+");
        switch (parts[0].toUpperCase()) {
            case "V" -> {
                if (parts.length != 2) {
                    throw new IllegalArgumentException("V requires one argument at line "
                            + lineNumber);
                }
                graph.addVertex(parseVertex(parts[1], lineNumber, vertexParser));
            }
            case "E" -> {
                if (parts.length != 3) {
                    throw new IllegalArgumentException("E requires two arguments at line "
                            + lineNumber);
                }
                V from = parseVertex(parts[1], lineNumber, vertexParser);
                V to = parseVertex(parts[2], lineNumber, vertexParser);
                graph.addEdge(from, to);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown command '" + parts[0] + "' at line " + lineNumber);
        }
    }

    private static <V> V parseVertex(String token, int lineNumber, Function<String, V> parser) {
        try {
            return parser.apply(token);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Invalid vertex '" + token + "' at line " + lineNumber, e);
        }
    }
}
