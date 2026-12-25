package ru.nsu.govorukhina.task113;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for a simplifying function.
 */
public class SimplyfyTest {

    @Test
    void evaluatesConstantExpressions() {
        assertEquals("7", Expression.parse("(3+4)").simplify().toString());
        assertEquals("14", Expression.parse("((2*5)+(8/2))").simplify().toString());
    }

    @Test
    void partiallyEvaluatesConstantSubtrees() {
        assertEquals("(7+x)", Expression.parse("((3+4)+x)").simplify().toString());
    }

    @Test
    void simplifiesMultiplicationByZero() {
        assertEquals("0", Expression.parse("(0*x)").simplify().toString());
        assertEquals("0", Expression.parse("((x+5)*0)").simplify().toString());
        assertEquals("0", Expression.parse("(x*(3-3))").simplify().toString());
    }

    @Test
    void simplifiesMultiplicationByOne() {
        assertEquals("x", Expression.parse("(1*x)").simplify().toString());
        assertEquals("(x+2)", Expression.parse("((x+2)*1)").simplify().toString());
        assertEquals("x", Expression.parse("(x*(4-3))").simplify().toString());
    }

    @Test
    void simplifiesSubtractionOfIdenticalExpressions() {
        assertEquals("0", Expression.parse("(x-x)").simplify().toString());
        assertEquals("0", Expression.parse("((2*x)-(2*x))").simplify().toString());
    }

    @Test
    void simplifiesSubtractionAfterSubtreesAreSimplified() {
        assertEquals("0", Expression.parse("((1*x)-(x*(4-3)))").simplify().toString());
    }

    @Test
    void simplifiesDerivativeOutput() {
        Expression derivative = Expression.parse("(3+(2*x))").derivative("x");
        assertEquals("2", derivative.simplify().toString());
    }

    @Test
    void doesNotMutateOriginalExpression() {
        Expression original = Expression.parse("((1*x)+(2*3))");
        Expression simplified = original.simplify();
        assertEquals("((1*x)+(2*3))", original.toString());
        assertEquals("(x+6)", simplified.toString());
    }
}
