package dsa.stack;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 739. Daily Temperatures
 * https://leetcode.com/problems/daily-temperatures/
 *
 * Pattern:    monotonic stack
 * Idea:       stek INDEKSA dana koji još čekaju topliji dan (temperature na steku opadaju odozdo nagore).
 *             Novi dan: dok je topliji od dana na vrhu → pop i answer[idx] = i - idx (while: jedan dan reši više njih); pa push(i).
 *             Ko ostane na steku, nema toplijeg dana → 0 (new int[n]).
 * Complexity: O(n) time (svaki indeks jednom push, najviše jednom pop), O(n) space
 * Solved:     2026-12-04  ·  confidence: 1/3
 */
public class DailyTemperatures {

    // temperatures = [73,74,75,71,69,72,76,73]  ->  [1,1,4,2,1,1,0,0]
    // temperatures = [30,40,50,60]              ->  [1,1,1,0]
    // temperatures = [30,60,90]                 ->  [1,1,0]
    // answer[i] = koliko dana posle dana i do prvog TOPLIJEG dana; ako ga nema → 0.
    // 1 <= temperatures.length <= 10^5; 30 <= temperatures[i] <= 100
    // PAZI: na steku su INDEKSI dana koji čekaju, temperaturu čitaš sa temperatures[indeks].
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] answer = new int[n];                    // sve nule
        Deque<Integer> stack = new ArrayDeque<>();    // indeksi dana koji čekaju

        for (int i = 0; i < n; i++) {
            while (!stack.isEmpty() && temperatures[i] > temperatures[stack.peek()]) {
                int idx = stack.pop();
                answer[idx] = i - idx;
            }
            stack.push(i);
        }

        return answer;
    }
}
