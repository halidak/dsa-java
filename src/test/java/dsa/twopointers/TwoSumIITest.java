package dsa.twopointers;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class TwoSumIITest {

    private final TwoSumII solution = new TwoSumII();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertArrayEquals(new int[] {1, 2}, solution.twoSum(new int[] {2, 7, 11, 15}, 9));
    }

    @Test
    void example2() {
        assertArrayEquals(new int[] {1, 3}, solution.twoSum(new int[] {2, 3, 4}, 6));
    }

    @Test
    void example3Negative() {
        assertArrayEquals(new int[] {1, 2}, solution.twoSum(new int[] {-1, 0}, -1));
    }

    // --- ivični slučajevi ---

    @Test
    void sameValueTwice() {
        assertArrayEquals(new int[] {1, 2}, solution.twoSum(new int[] {1, 1, 3}, 2));
    }

    @Test
    void pairInTheMiddle() {
        assertArrayEquals(new int[] {4, 5}, solution.twoSum(new int[] {1, 2, 3, 4, 4, 9, 56, 90}, 8));
    }

    @Test
    void negativeAndPositive() {
        assertArrayEquals(new int[] {2, 4}, solution.twoSum(new int[] {-3, -1, 0, 2, 5}, 1));
    }
}
