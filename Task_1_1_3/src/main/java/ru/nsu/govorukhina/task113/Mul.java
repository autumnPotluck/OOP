package ru.nsu.govorukhina.task113;

import java.util.Map;
import java.util.Objects;

/**
 * The product of two expressions.
 */
public final class Mul extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Creates a product of two expressions.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Mul(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public Expression derivative(String variable) {
        Expression leftDerivative = left.derivative(variable);
        Expression rightDerivative = right.derivative(variable);
        return new Add(new Mul(leftDerivative, right), new Mul(left, rightDerivative));
    }

    @Override
    protected int eval(Map<String, Integer> bindings) {
        return left.eval(bindings) * right.eval(bindings);
    }

    @Override
    public Expression simplify() {
        Expression simLeft = left.simplify();
        Expression simRight = right.simplify();

        Number zero = new Number(0);
        Number one = new Number(1);

        if (simLeft.equals(zero) || simRight.equals(zero)) {
            return zero;
        }
        if (simLeft.equals(one)) {
            return simRight;
        }
        if (simRight.equals(one)) {
            return simLeft;
        }
        if (simLeft instanceof Number && simRight instanceof Number) {
            return new Number(simLeft.eval(Map.of()) * simRight.eval(Map.of()));
        }
        return new Mul(simLeft, simRight);
    }

    @Override
    public String toString() {
        return "(" + left + "*" + right + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mul mul)) {
            return false;
        }
        return Objects.equals(left, mul.left) && Objects.equals(right, mul.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right);
    }
}