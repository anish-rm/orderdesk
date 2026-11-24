package com.orderdesk.concurrency;

import java.util.concurrent.locks.ReentrantLock;

public class DeadlockRun {

    static class Account {
        final long id;
        long balanceCents;
        final ReentrantLock lock = new ReentrantLock();
        Account(long id, long balanceCents) { this.id = id; this.balanceCents = balanceCents; }
    }

    static final int TRANSFERS = 100_000;

    static void transferUnordered(Account from, Account to, long cents) {
        synchronized (from) {
            Thread.yield();                       // "let another thread run now" — widens the window so the deadlock is reliable
            synchronized (to) {
                from.balanceCents -= cents;
                to.balanceCents += cents;
            }
        }
    }

    static void transferOrdered(Account from, Account to, long cents) {
        Account first = from.id < to.id ? from : to;
        Account second = from.id < to.id ? to : from;
        synchronized (first) {
            synchronized (second) {
                from.balanceCents -= cents;
                to.balanceCents += cents;
            }
        }
    }

    static void transferTryLock(Account from, Account to, long cents) {
        while (true) {
            if (from.lock.tryLock()) {
                try {
                    if (to.lock.tryLock()) {
                        try {
                            from.balanceCents -= cents;
                            to.balanceCents += cents;
                            return;
                        } finally {
                            to.lock.unlock();
                        }
                    }
                } finally {
                    from.lock.unlock();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        String mode = args.length == 0 ? "deadlock" : args[0];
        Account a = new Account(1, 100_000);
        Account b = new Account(2, 100_000);

        Runnable aToB;
        Runnable bToA;
        switch (mode) {
            case "ordered":
                aToB = () -> { for (int i = 0; i < TRANSFERS; i++) transferOrdered(a, b, 1); };
                bToA = () -> { for (int i = 0; i < TRANSFERS; i++) transferOrdered(b, a, 1); };
                break;
            case "trylock":
                aToB = () -> { for (int i = 0; i < TRANSFERS; i++) transferTryLock(a, b, 1); };
                bToA = () -> { for (int i = 0; i < TRANSFERS; i++) transferTryLock(b, a, 1); };
                break;
            default:
                aToB = () -> { for (int i = 0; i < TRANSFERS; i++) transferUnordered(a, b, 1); };
                bToA = () -> { for (int i = 0; i < TRANSFERS; i++) transferUnordered(b, a, 1); };
        }

        // pid = the operating system's number for this process; jcmd needs it
        System.out.println("mode=" + mode + " pid=" + ProcessHandle.current().pid());

        Thread t1 = new Thread(aToB, "a-to-b");
        Thread t2 = new Thread(bToA, "b-to-a");
        t1.start();
        t2.start();
        t1.join(3000);
        t2.join(3000);
        System.out.println("mode=" + mode + " a-to-b " + t1.getState() + ", b-to-a " + t2.getState()
                + ", a=" + a.balanceCents + ", b=" + b.balanceCents);
        // no System.exit on purpose: in mode "deadlock" the JVM stays alive — take the dump, then Ctrl-C
    }
}