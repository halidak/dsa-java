package dsa.stack;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 150. Evaluate Reverse Polish Notation
 * https://leetcode.com/problems/evaluate-reverse-polish-notation/
 *
 * Pattern:    stack
 * Idea:       (popuni kad rešiš)
 * Complexity: (popuni kad rešiš)
 * Solved:     2026-12-01  ·  confidence: ?/3
 */
public class EvaluateReversePolishNotation {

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
            if (t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/")) {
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
            else {
                stack.push(Integer.parseInt(t));
            }
        }

        return stack.pop();
    }
}
