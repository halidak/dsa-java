package dsa.twopointers;

/**
 * 167. Two Sum II - Input Array Is Sorted
 * https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/
 *
 * Pattern:    two pointers
 * Idea:       niz je sortiran: i na početak, j na kraj. Zbir == target -> vrati {i+1, j+1}
 *             (1-indexed!); zbir > target -> j-- (najveći broj ne ide ni sa najmanjim);
 *             zbir < target -> i++. U svakom krugu pomeri SAMO JEDAN pokazivač.
 * Complexity: O(n) vreme, O(1) memorija
 * Solved:     2026-11-23 (15 min)  ·  confidence: 2/3
 */
public class TwoSumII {

    // numbers = [2,7,11,15], target = 9   ->  [1,2]
    // numbers = [2,3,4],     target = 6   ->  [1,3]
    // numbers = [-1,0],      target = -1  ->  [1,2]
    // Indeksi se vraćaju od 1, ne od 0. Postoji tačno jedno rešenje. Samo O(1) dodatne memorije.
    public int[] twoSum(int[] numbers, int target) {
        int i = 0;
        int j = numbers.length - 1;

        while(i < j){
            if(numbers[i] + numbers[j] == target){
                return new int[]{i + 1, j +1};
            }

            else if(numbers[i] + numbers[j] > target){
                j--;
            }

            else if(numbers[i] + numbers[j] < target){
                i++;
            }

            
        }
        return new int[] {};
    }
}
