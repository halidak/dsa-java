package dsa.stack;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 20. Valid Parentheses
 * https://leetcode.com/problems/valid-parentheses/
 *
 * Pattern:    stack
 * Idea:       TODO (popuni kad rešiš)
 * Complexity: TODO
 * Solved:     TODO  ·  confidence: ?/3
 */
public class ValidParentheses {

    // s = "()"      ->  true
    // s = "()[]{}"  ->  true
    // s = "(]"      ->  false
    // s = "([])"    ->  true
    // s = "([)]"    ->  false
    // String je ispravan ako: 1) svaka otvorena zagrada se zatvara ISTOM vrstom,
    // 2) zatvara se pravim redosledom, 3) svaka zatvorena ima svoju otvorenu.
    // 1 <= s.length <= 10^4, s ima samo '()[]{}'
    public boolean isValid(String s) {
       Deque<Character> stack = new ArrayDeque<>();

       for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);

            if(c == '(' || c == '[' || c == '{'){
                stack.push(c);
            }

            else{
                if (stack.isEmpty()) {
                    return false;
                }
                
                char top = stack.pop();

                if(c == ')' && top != '('){
                    return false;
                }
                else if(c == ']' && top != '['){
                    return false;
                }
                else if(c == '}' && top != '{'){
                    return false;
                }
            }
       }

       return stack.isEmpty();
    }
}
