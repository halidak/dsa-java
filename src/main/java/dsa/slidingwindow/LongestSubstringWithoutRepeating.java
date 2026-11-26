package dsa.slidingwindow;

import java.util.HashSet;

/**
 * 3. Longest Substring Without Repeating Characters
 * https://leetcode.com/problems/longest-substring-without-repeating-characters/
 *
 * Pattern:    sliding window (dinamički prozor)
 * Idea:       HashSet<Character> čuva znakove koji su SAD u prozoru [left, right]. Novi znak već
 *             u setu → WHILE izbacuj s.charAt(left) i left++ dok ga ne bude (ne if, ne removeAll).
 *             Pa add, pa max = Math.max(max, right - left + 1) u svakom koraku.
 * Complexity: O(n) vreme (svaki znak jednom uđe, najviše jednom izađe), O(k) memorija (k = različiti znakovi)
 * Solved:     2026-11-26 (25 min)  ·  confidence: 1/3
 */
public class LongestSubstringWithoutRepeating {

    // s = "abcabcbb"  ->  3   ("abc")
    // s = "bbbbb"     ->  1   ("b")
    // s = "pwwkew"    ->  3   ("wke"; "pwke" NE važi, to je podniz sa preskakanjem, ne podstring)
    // Vrati dužinu najdužeg PODSTRINGA (uzastopni znakovi) u kom se nijedan znak ne ponavlja.
    // 0 <= s.length() <= 5 * 10^4, s ima slova, cifre, simbole i razmake
    public int lengthOfLongestSubstring(String s) {
        int left = 0;
        HashSet<Character> seen = new HashSet<>();
        int count = 0;

        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);
            while(seen.contains(c)){              // while, ne if: izbacuj dok duplikat ne izađe
                seen.remove(s.charAt(left));
                left++;
            }

            seen.add(c);
            count = Math.max(count, i - left + 1);
        }

        return count;
    }
}
