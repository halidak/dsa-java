package dsa.stack;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 20. Valid Parentheses
 * https://leetcode.com/problems/valid-parentheses/
 *
 * Pattern:    stack
 * Idea:       otvorene zagrade na stek (ArrayDeque). Zatvorena: ako je stek prazan → false;
 *             inače pop i proveri da je skinuta njen par (3 if-a), ako nije → false.
 *             Na kraju return stack.isEmpty() (ostala nezatvorena → false).
 *             PRVO isEmpty, PA pop (pop nad praznim baca izuzetak).
 * Complexity: O(n) vreme, O(n) memorija (stek)
 * Solved:     2026-11-27 (20 min)  ·  confidence: 2/3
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
