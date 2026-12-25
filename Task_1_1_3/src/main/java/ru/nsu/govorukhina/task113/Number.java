package ru.nsu.govorukhina.task113;

import java.util.Map;
import java.util.Objects;

/**
 * A constant numeric expression.
 */
public final class Number extends Expression {

    private final int value;

    /**
     * Creates a constant expression.
     *
     * @param value the constant value
     */
    public Number(int value) {
        this.value = value;
    }

    @Override
    public Expression derivative(String variable) {
        return new Number(0);
    }

    @Override
    protected int eval(Map<String, Integer> bindings) {
        return value;
    }

    @Override
    public Expression simplify() {
        return new Number(value);
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Number number)) {
            return false;
        }
        return value == number.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}