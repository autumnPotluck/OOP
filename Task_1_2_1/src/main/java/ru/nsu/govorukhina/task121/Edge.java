package ru.nsu.govorukhina.task121;

import java.util.Objects;

/**
 * A directed edge from one vertex to another.
 *
 * @param from the source vertex
 * @param to the target vertex
 * @param <V> the vertex type
 */
public record Edge<V>(V from, V to) {

    public Edge {
        Objects.requireNonNull(from, "Source vertex must not be null");
        Objects.requireNonNull(to, "Target vertex must not be null");
    }

    @Override
    public String toString() {
        return from + "->" + to;
    }
}