package es.us.dp1.l3_04_24_25.pandemic.customAssertions;

import static org.junit.jupiter.api.Assertions.fail;

public class customAssertions {
    public static void assertGreaterThanOrEqual(int expected, int actual, String message) {
        if (actual < expected) {
            fail(message + ": Se esperaba " + expected + " o mayor, pero fue " + actual);
        }
    }

    public static void assertGreaterThanOrEqual(int expected, int actual) {
        assertGreaterThanOrEqual(expected, actual, "El valor actual no cumple con la condición");
    }
    public static void assertGreaterThan(int expected, int actual, String message) {
        if (actual <= expected) {
            fail(message + ": Se esperaba un número mayor que " + expected + ", pero fue " + actual);
        }
    }

    public static void assertGreaterThan(int expected, int actual) {
        assertGreaterThan(expected, actual, "El valor actual no cumple con la condición");
    }

}
