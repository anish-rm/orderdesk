package com.orderdesk;

public class Recursion {
    private int depth;
    int dive(int n) { depth = n; return dive(n + 1); }
    int depth() { return depth; }

    public static void main(String[] args) {
        Recursion r = new Recursion();
        try {
            r.dive(0);
        } catch (StackOverflowError e) {
            System.out.println("depth  = " + r.depth());
            System.out.println("frames = " + e.getStackTrace().length);
        }
    }
}
