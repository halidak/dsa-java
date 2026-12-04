package dsa.stack;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class DailyTemperaturesTest {

    private final DailyTemperatures solution = new DailyTemperatures();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertArrayEquals(new int[]{1, 1, 4, 2, 1, 1, 0, 0},
                solution.dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}));
    }

    @Test
    void example2() {
        assertArrayEquals(new int[]{1, 1, 1, 0}, solution.dailyTemperatures(new int[]{30, 40, 50, 60}));
    }

    @Test
    void example3() {
        assertArrayEquals(new int[]{1, 1, 0}, solution.dailyTemperatures(new int[]{30, 60, 90}));
    }

    // --- ivični slučajevi ---

    @Test
    void singleDay() {
        assertArrayEquals(new int[]{0}, solution.dailyTemperatures(new int[]{50}));
    }

    @Test
    void decreasingNoWarmerDay() {
        // niko ne dočeka topliji dan → sve nule
        assertArrayEquals(new int[]{0, 0, 0, 0}, solution.dailyTemperatures(new int[]{90, 80, 70, 60}));
    }

    @Test
    void equalIsNotWarmer() {
        // ista temperatura NIJE toplija: 70 čeka do 71
        assertArrayEquals(new int[]{2, 1, 0}, solution.dailyTemperatures(new int[]{70, 70, 71}));
    }

    @Test
    void oneWarmDayAnswersMany() {
        // 75 odjednom rešava 72, 71 i 70 (while, ne if)
        assertArrayEquals(new int[]{3, 2, 1, 0}, solution.dailyTemperatures(new int[]{72, 71, 70, 75}));
    }
}
