package com.orderdesk;

public class Recursion {
    static int depth;                                  // measurement only — static state is a LeetCode habit; it's here so the catch can read it

    static int dive(int n) { depth = n; return dive(n + 1); }

    public static void main(String[] args) {
//        try {                                          // try { … } catch (X e) { … }: if X is thrown inside the braces, jump to the catch block instead of dying — Day 13 covers it properly
            dive(0);
//        } catch (StackOverflowError e) {
//            System.out.println("depth  = " + depth);
//            System.out.println("frames = " + e.getStackTrace().length);
//        }
    }
}