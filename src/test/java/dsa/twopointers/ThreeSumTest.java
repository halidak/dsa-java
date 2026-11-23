package dsa.twopointers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Test;

class ThreeSumTest {

    private final ThreeSum solution = new ThreeSum();

    // Redosled trojki i brojeva u trojci nije bitan, pa ih pre poređenja sortiramo.
    private static List<List<Integer>> normalize(List<List<Integer>> triplets) {
        List<List<Integer>> out = new ArrayList<>();
        for (List<Integer> t : triplets) {
            List<Integer> copy = new ArrayList<>(t);
            copy.sort(Comparator.naturalOrder());
            out.add(copy);
        }
        out.sort(Comparator.<List<Integer>>comparingInt(t -> t.get(0))
                .thenComparingInt(t -> t.get(1))
                .thenComparingInt(t -> t.get(2)));
        return out;
    }

    private void check(List<List<Integer>> expected, int[] nums) {
        assertEquals(normalize(expected), normalize(solution.threeSum(nums)));
    }

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        check(List.of(List.of(-1, -1, 2), List.of(-1, 0, 1)), new int[] {-1, 0, 1, 2, -1, -4});
    }

    @Test
    void example2NoTriplet() {
        check(List.of(), new int[] {0, 1, 1});
    }

    @Test
    void example3AllZeros() {
        check(List.of(List.of(0, 0, 0)), new int[] {0, 0, 0});
    }

    // --- ivični slučajevi ---

    @Test
    void moreZerosNoDuplicateTriplets() {
        check(List.of(List.of(0, 0, 0)), new int[] {0, 0, 0, 0});
    }

    @Test
    void allPositiveNoTriplet() {
        check(List.of(), new int[] {1, 2, 3});
    }

    @Test
    void sameNumberInsideTriplet() {
        check(List.of(List.of(-2, 0, 2), List.of(-2, 1, 1)), new int[] {-2, 0, 1, 1, 2});
    }

    @Test
    void manyDuplicates() {
        check(List.of(
                List.of(-4, -2, 6), List.of(-4, 0, 4), List.of(-4, 1, 3),
                List.of(-4, 2, 2), List.of(-2, -2, 4), List.of(-2, 0, 2)),
                new int[] {-4, -2, -2, -2, 0, 1, 2, 2, 2, 3, 3, 4, 4, 6, 6});
    }
}
