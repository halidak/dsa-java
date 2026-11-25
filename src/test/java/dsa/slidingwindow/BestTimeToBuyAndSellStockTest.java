package dsa.slidingwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BestTimeToBuyAndSellStockTest {

    private final BestTimeToBuyAndSellStock solution = new BestTimeToBuyAndSellStock();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertEquals(5, solution.maxProfit(new int[] {7, 1, 5, 3, 6, 4}));
    }

    @Test
    void example2NoProfit() {
        assertEquals(0, solution.maxProfit(new int[] {7, 6, 4, 3, 1}));
    }

    // --- ivični slučajevi ---

    @Test
    void singleDay() {
        // samo jedan dan: nemaš kad da prodaš
        assertEquals(0, solution.maxProfit(new int[] {5}));
    }

    @Test
    void sellMustBeAfterBuy() {
        // najveća razlika 9 - 1 = 8 NE važi: 9 je PRE 1
        assertEquals(2, solution.maxProfit(new int[] {9, 2, 4, 1, 3}));
    }

    @Test
    void increasing() {
        assertEquals(4, solution.maxProfit(new int[] {1, 2, 3, 4, 5}));
    }
}
