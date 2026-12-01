package dsa.stack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EvaluateReversePolishNotationTest {

    private final EvaluateReversePolishNotation solution = new EvaluateReversePolishNotation();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertEquals(9, solution.evalRPN(new String[]{"2", "1", "+", "3", "*"}));
    }

    @Test
    void example2() {
        assertEquals(6, solution.evalRPN(new String[]{"4", "13", "5", "/", "+"}));
    }

    @Test
    void example3() {
        assertEquals(22, solution.evalRPN(new String[]{"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}));
    }

    // --- ivični slučajevi ---

    @Test
    void singleNumber() {
        assertEquals(7, solution.evalRPN(new String[]{"7"}));
    }

    @Test
    void subtractionOrder() {
        // 4 - 2, ne 2 - 4
        assertEquals(2, solution.evalRPN(new String[]{"4", "2", "-"}));
    }

    @Test
    void divisionOrder() {
        // 6 / 3, ne 3 / 6
        assertEquals(2, solution.evalRPN(new String[]{"6", "3", "/"}));
    }

    @Test
    void negativeNumberToken() {
        // "-3" je broj, ne operacija
        assertEquals(-6, solution.evalRPN(new String[]{"-3", "2", "*"}));
    }

    @Test
    void divisionTruncatesTowardZero() {
        // -7 / 2 = -3.5 → -3 (ka nuli, ne -4)
        assertEquals(-3, solution.evalRPN(new String[]{"-7", "2", "/"}));
    }
}
