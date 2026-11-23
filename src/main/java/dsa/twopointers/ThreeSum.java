package dsa.twopointers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 15. 3Sum
 * https://leetcode.com/problems/3sum/
 *
 * Pattern:    two pointers
 * Idea:       sortiraj; fiksiraj nums[i], pa na ostatku Two Sum II (j = i+1, k = kraj) za
 *             zbir -nums[i]. Kad nađeš: add, j++ i k--. Duplikati: preskoči isti nums[i]
 *             (continue) i posle nalaska preskoči isti nums[j]. Vraćaš VREDNOSTI, ne indekse.
 * Complexity: O(n²) vreme, O(1) dodatne memorije (bez rezultata; sort u mestu)
 * Solved:     2026-11-23 (ideja moja, kod uz hintove, duplikati uz rešenje)  ·  confidence: 1/3
 */
public class ThreeSum {

    // nums = [-1,0,1,2,-1,-4]  ->  [[-1,-1,2],[-1,0,1]]
    // nums = [0,1,1]           ->  []
    // nums = [0,0,0]           ->  [[0,0,0]]
    // Pročitaj u zadatku: koji indeksi smeju da se koriste i da li rezultat sme da ima ISTE trojke dva puta.
    public List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();

        Arrays.sort(nums);

       for(int i = 0; i < nums.length - 2; i++){
           if(i > 0 && nums[i] == nums[i - 1]){
               continue;
           }
           int j = i + 1;
           int k = nums.length - 1;

           while (j < k){
               int sum = nums[j] + nums[k];
               if(sum == -nums[i]){
                   result.add(Arrays.asList(nums[i], nums[j], nums[k]));
                   j++;
                   k--;
                   while(j < k && nums[j] == nums[j - 1]){
                       j++;
                   }
               }
               else if(sum > -nums[i]){
                   k--;
               }
               else {
                   j++;
               }
           }
       }
       return result;
    }
}
