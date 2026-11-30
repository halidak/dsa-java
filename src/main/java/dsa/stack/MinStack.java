package dsa.stack;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 155. Min Stack
 * https://leetcode.com/problems/min-stack/
 *
 * Pattern:    stack (design)
 * Idea:       dva steka kao polja klase: stack (brojevi) i minStack (minimum u svakom trenutku).
 *             push: u stack val; u minStack val ako je prazan, inače Math.min(val, minStack.peek()).
 *             pop: skini sa OBA (svaki red = par broj + minimum). top: stack.peek(). getMin: minStack.peek().
 *             Jedna promenljiva min ne radi: posle pop-a ne zna koji je minimum bio pre.
 * Complexity: O(1) vreme za svaku metodu, O(n) memorija (minStack)
 * Solved:     2026-11-30  ·  confidence: 1/3
 */
public class MinStack {

    // Napravi stek koji podržava push, pop, top i getMin, SVE u O(1).
    //
    // MinStack minStack = new MinStack();
    // minStack.push(-2);
    // minStack.push(0);
    // minStack.push(-3);
    // minStack.getMin();  -> -3
    // minStack.pop();
    // minStack.top();     ->  0
    // minStack.getMin();  -> -2
    //
    // -2^31 <= val <= 2^31 - 1
    // pop, top i getMin se pozivaju samo kad stek NIJE prazan.
    // Najviše 3 * 10^4 poziva ukupno.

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
        else {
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
