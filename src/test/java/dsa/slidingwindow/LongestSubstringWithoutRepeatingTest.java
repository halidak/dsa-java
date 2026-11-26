package dsa.slidingwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LongestSubstringWithoutRepeatingTest {

    private final LongestSubstringWithoutRepeating solution = new LongestSubstringWithoutRepeating();

    // --- primeri sa LeetCode-a ---

    @Test
    void example1() {
        assertEquals(3, solution.lengthOfLongestSubstring("abcabcbb"));
    }

    @Test
    void example2AllSame() {
        assertEquals(1, solution.lengthOfLongestSubstring("bbbbb"));
    }

    @Test
    void example3() {
        assertEquals(3, solution.lengthOfLongestSubstring("pwwkew"));
    }

    // --- ivični slučajevi ---

    @Test
    void empty() {
        assertEquals(0, solution.lengthOfLongestSubstring(""));
    }

    @Test
    void singleSpace() {
        // razmak je isto znak
        assertEquals(1, solution.lengthOfLongestSubstring(" "));
    }

    @Test
    void duplicateNotAtStart() {
        // ponovljeno b je u sredini prozora "abc": prozor posle je "cb"
        assertEquals(3, solution.lengthOfLongestSubstring("abcb"));
    }

    @Test
    void dvdf() {
        // "vdf": novi početak nije odmah posle kraja starog prozora
        assertEquals(3, solution.lengthOfLongestSubstring("dvdf"));
    }

    @Test
    void allUnique() {
        assertEquals(6, solution.lengthOfLongestSubstring("abc123"));
    }
}
