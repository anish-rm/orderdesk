package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClasspathTest {


    // Given helper: true if the JVM running THIS test can find the class on its classpath.
    private static boolean isLoadable(String fullyQualifiedName) {
        try {
            Class.forName(fullyQualifiedName);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Test
    void whichBucketsReachTheTestRuntimeClasspath() {
        // guava is declared implementation. Visible when the TEST runs?
        assertEquals(true, isLoadable("com.google.common.collect.ImmutableList"));

        // This class lives in failureaccess — a jar you never declared; guava's POM asks for it.
        assertEquals(true, isLoadable("com.google.common.util.concurrent.internal.InternalFutureFailureAccess"));

        // junit-platform-launcher is declared testRuntimeOnly. Visible when the TEST runs?
        assertEquals(true, isLoadable("org.junit.platform.launcher.Launcher"));

        // A class from main code (no dependency line anywhere). Visible when the TEST runs?
        assertEquals(true, isLoadable("com.orderdesk.io.OrderExporter"));

    }
}