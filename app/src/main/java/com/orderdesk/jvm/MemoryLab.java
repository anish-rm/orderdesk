package com.orderdesk.jvm;

import java.util.ArrayList;
import java.util.List;

public class MemoryLab {
    private static int depth = 0;

    public static void main(String[] args) {
        String mode = args.length == 0 ? "limits" : args[0];
        switch (mode) {
            case "limits" -> limits();
            case "oom" -> oom();
            case "depth" -> depth();
            default -> System.out.println("usage: limits | oom | depth");
        }
    }

    static void limits() {
        Runtime rt = Runtime.getRuntime();
        System.out.println("max heap MB  = " + rt.maxMemory() / 1024 / 1024);
        System.out.println("committed MB = " + rt.totalMemory() / 1024 / 1024);
    }

    static void oom() {
        List<byte[]> kept = new ArrayList<>();
        try {
            while (true) {
                kept.add(new byte[1024 * 1024]);          // one 1 MB block, kept ALIVE through the list
            }
        } catch (OutOfMemoryError e) {
            // Error is catchable (D17)
            kept.clear();                                     // drop every block → all garbage no
            System.out.println("blocks kept before OOM = " + kept.size());
            System.out.println("message                = " + e.getMessage());
        }
        byte[] after = new byte[1024 * 1024];
        System.out.println("allocation after OOM   = " + after.length + " bytes, OK");
    }

    static void depth() {
        try {
            dive();
        } catch (StackOverflowError e) {
            System.out.println("frames before overflow = " + depth);
        }
    }

    static void dive() {
        depth++;
        dive();
    }
}