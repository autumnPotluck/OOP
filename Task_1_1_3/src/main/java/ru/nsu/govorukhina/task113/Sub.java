package ru.nsu.govorukhina.task113;

import java.util.Map;
import java.util.Objects;

/**
 * The difference of two expressions.
 */
public final class Sub extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Creates a difference of two expressions.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Sub(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public Expression derivative(String variable) {
        return new Sub(left.derivative(variable), right.derivative(variable));
    }

    @Override
    protected int eval(Map<String, Integer> bindings) {
        return left.eval(bindings) - right.eval(bindings);
    }

    @Override
    public Expression simplify() {
        Expression simLeft = left.simplify();
        Expression simRight = right.simplify();
        if (simLeft.equals(simRight)) {
            return new Number(0);
        }
        if (simLeft instanceof Number && simRight instanceof Number) {
            return new Number(simLeft.eval(Map.of()) - simRight.eval(Map.of()));
        }
        return new Sub(simLeft, simRight);
    }

    @Override
    public String toString() {
        return "(" + left + "-" + right + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sub sub)) {
            return false;
        }
        return Objects.equals(left, sub.left) && Objects.equals(right, sub.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right);
    }
}