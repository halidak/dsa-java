package dsa.stack;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidParenthesesTest {

    private final ValidParentheses solution = new ValidParentheses();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertTrue(solution.isValid("()"));
    }

    @Test
    void example2() {
        assertTrue(solution.isValid("()[]{}"));
    }

    @Test
    void example3WrongType() {
        assertFalse(solution.isValid("(]"));
    }

    @Test
    void example4Nested() {
        assertTrue(solution.isValid("([])"));
    }

    @Test
    void example5WrongOrder() {
        assertFalse(solution.isValid("([)]"));
    }

    // ivične slučajeve dodajemo kad rešiš
}
