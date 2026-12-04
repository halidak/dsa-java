package dsa;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//Input: strs = ["eat","tea","tan","ate","nat","bat"]

// Output: [["bat"],["nat","tan"],["ate","eat","tea"]]

public class ponavljanja {
    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();

        for(int i = 0; i < strs.length; i++){
            char[] chars = strs[i].toCharArray();
            Arrays.sort(chars);

            String key = new String(chars);

            map.computeIfAbsent(key, k -> new ArrayList<>()).add(strs[i]);
        }

        return new ArrayList<>(map.values());

    }


        //Input: nums = [1,1,1,2,2,3], k = 2

        // Output: [1,2]


    public int[] topKFrequent(int[] nums, int k) {
        // HashMap<Integer, Integer> seen = new HashMap<>();

        // for(int i = 0; i < nums.length; i++){
        //     seen.put(nums[i], seen.getOrDefault(nums[i], 0) + 1);            
        // }

        // Map<Integer, List<Integer>> byCount = new HashMap<>();

        // seen.forEach((number, count) -> {
        //     byCount.computeIfAbsent(count, x -> new ArrayList<>()).add(number);
        // });

        // int[] result = new int[k];
        // int idx = 0;

        // for(int key = nums.length - 1; key >= 1; key--){
        //     if(byCount.containsKey(key)){
        //         for(int num: byCount.get(key)){
        //             result[idx] = num;
        //             idx++;
        //             if (idx == k){
        //                 return result;
        //             }
        //         }
        //     }
        // }

        // return result;


        HashMap<Integer, Integer> seen = new HashMap<>();

        for(int i = 0; i < nums.length; i++){
            seen.put(nums[i], seen.getOrDefault(nums[i], 0) + 1);
        }

        Map<Integer, List<Integer>> byCount = new HashMap<>();

        seen.forEach((num, count) -> {
            byCount.computeIfAbsent(count, x -> new ArrayList<>()).add(num);
        });

        int[] result = new int[k];
        int idx = 0;

        for(int i = nums.length - 1; i >= 1; i--){
            if (byCount.containsKey(i)) {
                for(int num: byCount.get(i)){
                    result[idx] = num;
                    idx++;
                    if(idx == k){
                        return  result;
                    }
                }
            }
        }

        return  result;

    }

    // ["a-b", "c"]  ->  "3#a-b1#c"
    public String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();

        for(String s: strs){
            int len = s.length();
            sb.append(len);
            sb.append("#");
            sb.append(s);
        }

        return sb.toString();
    }

    // "3#a-b1#c"  ->  ["a-b", "c"]
    public List<String> decode(String s) {
        List<String> result = new ArrayList<>();
        int i = 0;

        while (i < s.length()){
            int j = s.indexOf("#", i);
            Integer len = Integer.parseInt(s.substring(i, j));
            String word = s.substring(j + 1, j + 1 + len);
            result.add(word);
            i = j + 1 + len;
        }

        return result;
    }

    // "A man, a plan, a canal: Panama"  ->  true
    // "race a car"                      ->  false
    public boolean isPalindrome(String str) {
        int left = 0;
        int right = str.length() - 1;

        while(left < right){
            while(left < right && !Character.isLetterOrDigit(left)){
                left++;
            }
            while(left < right && !Character.isLetterOrDigit(right)){
                right--;
            }

            if(Character.toLowerCase(str.charAt(left)) != Character.toLowerCase(right)){
                return false;
            }
    
            left++;
            right--;
        }

        return true;
    }

    // ["a-b", "c"]  ->  "3#a-b1#c"
    public String encode2(List<String> strs) {
        StringBuilder sb = new StringBuilder();
        for (String s : strs) {
            // dodaj: dužinu, pa '#', pa samu reč
            sb.append(s.length());
            sb.append("#");
            sb.append(s);
        }
        return sb.toString();
    }


    // "3#a-b1#c"  ->  ["a-b", "c"]
    public List<String> decode2(String str) {
        List<String> result = new ArrayList<>();
        int i = 0;

        while(i < str.length()){
            int j = str.indexOf("#", i);
            int len = Integer.parseInt(str.substring(i, j));
            String word = str.substring(1 + j, 1 + j + len);
            result.add(word);
            j = j + 1 + len;
        }

        return result;
    }

    public int[] twoSum2(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();

        for(int i = 0; i < nums.length; i++){
            int fali = target - nums[i];

            if(seen.containsKey(fali)){
                return new int[]{seen.get(fali), i};
            }

            seen.put((nums[i]), i);
        }

        return new int[]{};
    }

    public boolean containsDuplicate2(int[] nums) {
        Set<Integer> seen = new HashSet<>();

        for(int i = 0; i < nums.length; i++){
            if(seen.contains(nums[i])){
                return true;
            }

            seen.add(nums[i]);
        }

        return false;
    }

    // nums = [-1,0,1,2,-1,-4]  ->  [[-1,-1,2],[-1,0,1]]
    // nums = [0,1,1]           ->  []
    // nums = [0,0,0]           ->  [[0,0,0]]
    public List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();

        Arrays.sort(nums);

        for(int i = 0; i < nums.length; i++){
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
                else{
                    j++;
                }
            }
        }
        return result;
    }

    // "A man, a plan, a canal: Panama"  ->  true
    // "race a car"                      ->  false
    public boolean isPalindrome2(String str) {
        int left = 0;
        int right = str.length() - 1;

        while(left < right){
            while(left < right && !Character.isLetterOrDigit(str.charAt(left))){
                left++;
            }

            while(left < right && !Character.isLetterOrDigit(str.charAt(right))){
                right--;
            }

            if(Character.toLowerCase(str.charAt(left)) != Character.toLowerCase(str.charAt(right))){
                return false;
            }

            left++;
            right--;
        }

        return true;
    }


      // prices = [7,1,5,3,6,4]  ->  5   (kupi dana 1 po 1, prodaj dana 4 po 6)
    // prices = [7,6,4,3,1]    ->  0   (nema profita, ne kupuješ)
    // Kupuješ JEDNOG dana, prodaješ nekog KASNIJEG dana. Vrati najveći profit (ili 0).
    // 1 <= n <= 10^5, 0 <= prices[i] <= 10^4
    public int maxProfit(int[] prices) {
        int buy = 0;
        int max = 0;

        for(int sell = 1; sell < prices.length; sell++){
            if(prices[sell] > prices[buy]){
                int profit = prices[sell] - prices[buy];
                if(profit > max){
                    max = profit;
                }
            }

            else {
                buy = sell;
            }
        }

        return max;
    }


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

            while(seen.contains(c)){
                seen.remove(s.charAt(left));
                left++;
            }

            seen.add(c);
            count = Math.max(count, i - left + 1);
        }
        return count;
    }

    public int maxArea(int[] height) {
        int left = 0;
        int right = height.length - 1;
        int max = Math.min(height[left], height[right]) * right;

        while(left < right){
            int min = Math.min(height[left], height[right]);
            int temp = min * (right - left);
            if(temp > max){
                max = temp;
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

    //Input: numbers = [2,7,11,15], target = 9
    // Output: [1,2]
    // Explanation: The sum of 2 and 7 is 9. Therefore, index1 = 1, index2 = 2. We return [1, 2].
    public int[] twoSum(int[] numbers, int target) {
        int left = 0;
        int right = numbers.length - 1;

        while(left < right){
            if(numbers[left] + numbers[right] == target){
                return new int[]{left + 1, right + 1};
            }
            else if(numbers[left] + numbers[right] > target){
                right--;
            }
            else if(numbers[left] + numbers[right] < target){
                left++;
            }
        }

        return new int[]{};
    }

     // ["a-b", "c"]  ->  "3#a-b1#c"
     public String encodeII(List<String> strs) {
        StringBuilder sb = new StringBuilder();

        for(String s: strs){
            sb.append(s.length());
            sb.append("#");
            sb.append(s);
        }

        return sb.toString();
     }


     // "3#a-b1#c"  ->  ["a-b", "c"]
    public List<String> decodeII(String s) {
        List<String> result = new ArrayList<>();
        int i = 0;

        while(i < s.length()){
            int j = s.indexOf("#", i);
            int len = Integer.parseInt(s.substring(i, j));
            String word = s.substring(j + 1, j + len + 1);
            result.add(word);
            i = j + len + 1;
        }

        return result;
    }

     // s = "abcabcbb"  ->  3   ("abc")
    // s = "bbbbb"     ->  1   ("b")
    // s = "pwwkew"    ->  3   ("wke"; "pwke" NE važi, to je podniz sa preskakanjem, ne podstring)
    // Vrati dužinu najdužeg PODSTRINGA (uzastopni znakovi) u kom se nijedan znak ne ponavlja.
    // 0 <= s.length() <= 5 * 10^4, s ima slova, cifre, simbole i razmake
    public int lengthOfLongestSubstringII(String s) {
        int left = 0;
        HashSet<Character> seen = new HashSet<>();
        int count = 0;

        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);
            while(seen.contains(c)){
                seen.remove(s.charAt(left));
                left++;
            }

            seen.add(c);
            count = Math.max(count, i - left + 1);
        }

        return count;
    }

    public boolean isPalindromeII(String str) {
        int left = 0;
        int right = str.length() - 1;

        while(left < right){
            while(left < right && !Character.isLetterOrDigit(str.charAt(left))){
                left++;
            }
            while(left < right && !Character.isLetterOrDigit(str.charAt(right))){
                right--;
            }

            if(Character.toLowerCase(str.charAt(left)) != Character.toLowerCase(str.charAt(right))){
                return false;
            }

            left++;
            right--;
        }

        return true;
    }

    public boolean isValid(String s) {
        Deque<Character> stack = new ArrayDeque<>();

        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);

            if(c == '{' || c == '[' || c == '('){
                stack.push(c);
            }

            else {
                if(stack.isEmpty()){
                    return false;
                }
                char top = stack.pop();
                
                if(c == '}' && top != '{'){
                    return false;
                }
                else if(c == ']' && top != '['){
                    return false;
                }
                else if (c == ')' && top != '('){
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

      // tokens = ["2","1","+","3","*"]  ->  9    ((2 + 1) * 3)
    // tokens = ["4","13","5","/","+"]  ->  6    (4 + (13 / 5))
    // tokens = ["10","6","9","3","+","-11","*","/","*","17","+","5","+"]  ->  22
    // Operacije: + - * /. Deljenje se odseca ka nuli (Java int deljenje to već radi).
    // Izraz je uvek ispravan, nema deljenja nulom, rezultat staje u int.
    // 1 <= tokens.length <= 10^4; token je operacija ili ceo broj u [-200, 200]
    // PAZI: "-11" je BROJ, ne minus. Stringove poredi sa equals, ne ==.
    public int evalRPN(String[] tokens) {
        Deque<Integer> stack = new ArrayDeque<>();

        for(int i = 0; i < tokens.length; i++){
            String t = tokens[i];
            if(t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/")){
                int b = stack.pop();
                int a = stack.pop();

                if(t.equals("+")){
                    stack.push(a + b);
                }
                else if(t.equals("-")){
                    stack.push(a - b);
                }
                else if(t.equals("*")){
                    stack.push(a * b);
                }
                else {
                    stack.push(a / b);
                }
        }
        else{
            stack.push(Integer.parseInt(t));
        }
    }
    return stack.pop();
}
   
}

// shortcut: drugi top-level tip u fajlu ne sme biti public
class MinStack {
    private Deque<Integer> stack;
    private Deque<Integer> minStack;


    public MinStack() {
    stack = new ArrayDeque<>();
    minStack = new ArrayDeque<>();
    }

    public void push(int val) {
    stack.push(val);
    if(minStack.isEmpty()){
        minStack.push(val);
    }
    else{
        minStack.push(Math.min(val, minStack.peek()));
    }
    }

    public void pop() {
    stack.pop();
    minStack.pop();
    }

    public int top() {
        return stack.peek();
    }

    public int getMin() {
        return minStack.peek();
    }
}