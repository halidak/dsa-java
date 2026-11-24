package dsa.twopointers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ContainerWithMostWaterTest {

    private final ContainerWithMostWater solution = new ContainerWithMostWater();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertEquals(49, solution.maxArea(new int[] {1, 8, 6, 2, 5, 4, 8, 3, 7}));
    }

    @Test
    void example2TwoWalls() {
        assertEquals(1, solution.maxArea(new int[] {1, 1}));
    }

    // --- ivični slučajevi ---

    @Test
    void smallExample() {
        // parovi: (0,1)=2, (0,2)=4, (1,2)=4
        assertEquals(4, solution.maxArea(new int[] {2, 5, 4}));
    }

    @Test
    void equalWallsAtEnds() {
        // prvi i poslednji zid: širina 4 * 4
        assertEquals(16, solution.maxArea(new int[] {4, 3, 2, 1, 4}));
    }

    @Test
    void tallestWallsNextToEachOther() {
        // 18 i 17 su susedi: širina 1 * 17 = 17 i to je ipak najbolje
        assertEquals(17, solution.maxArea(new int[] {2, 3, 4, 5, 18, 17, 6}));
    }

    @Test
    void zeroHeights() {
        assertEquals(0, solution.maxArea(new int[] {0, 0}));
    }

    @Test
    void increasing() {
        // 1..6: najbolje (2,5) -> 3 * 3 = 9, ili (1,5) -> 4 * 2 = 8...
        assertEquals(9, solution.maxArea(new int[] {1, 2, 3, 4, 5, 6}));
    }
}
