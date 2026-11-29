
package ru.nsu.tsydenov.gradebook;

/**
 * Represents an assessment grade.
 */
public enum Grade {
    EXCELLENT(5),
    GOOD(4),
    SATISFACTORY(3),
    FAIL(2),
    PASS(0);

    private final int value;

    Grade(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
