package dsa.stack;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MinStackTest {

    // --- primer sa LeetCode-a ---

    @Test
    void example1() {
        MinStack s = new MinStack();
        s.push(-2);
        s.push(0);
        s.push(-3);
        assertEquals(-3, s.getMin());
        s.pop();
        assertEquals(0, s.top());
        assertEquals(-2, s.getMin());
    }

    // --- primer sa papira: push 5, 2, 7, 2, 9, pa pop jedan po jedan ---

    @Test
    void popOneByOne() {
        MinStack s = new MinStack();
        s.push(5);
        s.push(2);
        s.push(7);
        s.push(2);
        s.push(9);
        assertEquals(2, s.getMin());
        s.pop(); // skinut 9
        assertEquals(2, s.getMin());
        s.pop(); // skinut 2
        assertEquals(2, s.getMin());
        s.pop(); // skinut 7
        assertEquals(2, s.getMin());
        s.pop(); // skinut 2
        assertEquals(5, s.getMin());
        assertEquals(5, s.top());
    }

    // --- ivični slučajevi ---

    @Test
    void singleElement() {
        MinStack s = new MinStack();
        s.push(1);
        assertEquals(1, s.top());
        assertEquals(1, s.getMin());
    }

    @Test
    void extremeValues() {
        MinStack s = new MinStack();
        s.push(Integer.MAX_VALUE);
        s.push(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, s.getMin());
        s.pop();
        assertEquals(Integer.MAX_VALUE, s.getMin());
    }
}
