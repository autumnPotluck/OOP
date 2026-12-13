package ru.nsu.govorukhina.task121;

import java.io.IOException;
import java.nio.file.Paths;

/**
 * Command line that reads a graph from a file and prints it.
 * The argument is the path to a graph file in the format described by GraphReader.
 */
public final class Main {

    private Main() {
    }

    /**
     * Runs the program.
     *
     * @param args the path to the graph file
     * @throws IOException if the file cannot be read
     */
    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            Graph<String> graph = Graph.read(Paths.get(args[0]));
            System.out.println(graph);
            System.out.println("Topological order: " + graph.topologicalSort());
            return;
        }

        // E.g.
        Graph<Integer> intGraph = new AdjacencyMatrixGraph<>();
        intGraph.addEdge(1, 2);
        intGraph.addEdge(1, 3);
        intGraph.addEdge(3, 4);
        intGraph.addEdge(2, 4);

        System.out.println("Integer graph: " + intGraph);
        System.out.println("Kahn sort: " + intGraph.topologicalSort(new KahnTopologicalSorter<>()));
        System.out.println("DFS sort:  " + intGraph.topologicalSort(new DfsTopologicalSorter<>()));
    }
}