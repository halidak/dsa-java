package dsa.twopointers;

/**
 * 11. Container With Most Water
 * https://leetcode.com/problems/container-with-most-water/
 *
 * Pattern:    two pointers
 * Idea:       left = 0, right = n-1 (najšira posuda). Površina = (right - left) * Math.min(dva zida),
 *             pamti max. Pa pomeri NIŽI zid: on je već dobio najširu moguću posudu, a sa bilo kojim
 *             bližim zidom voda je i dalje najviše njegove visine, a širina manja → ne može bolje.
 *             Pomeranje višeg zida ne može da poveća površinu. Jednaki zidovi: pomeri bilo koji.
 * Complexity: O(n) vreme, O(1) memorija
 * Solved:     2026-11-24 (15 min)  ·  confidence: 2/3
 */
public class ContainerWithMostWater {

    // height = [1,8,6,2,5,4,8,3,7]  ->  49   (zidovi na indeksu 1 i 8: širina 7, niži zid 7)
    // height = [1,1]                ->  1
    // Biraš DVA zida; voda = širina (razlika indeksa) * NIŽI od dva zida. Vrati najveću.
    // 2 <= n <= 10^5, 0 <= height[i] <= 10^4
    public int maxArea(int[] height) {
       int left = 0;
       int right = height.length - 1;
       int max = Math.min(height[left], height[right]) * right;

       while(left < right){
        int min = Math.min(height[left], height[right]);
        int tempMax = min * (right - left);
        if (tempMax >= max){
            max = tempMax;
        }
         
        if(height[left] > height[right]){
            right--;
        }

        else {
            left++;
        }
       }

       return max;
    }
    
}
