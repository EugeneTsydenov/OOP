
package ru.nsu.tsydenov.gradebook;

/**
 * Grades in the grade book.
 */
public enum Grade {
    /** Grade 5. */
    EXCELLENT(5),

    /** Grade 4. */
    GOOD(4),

    /** Grade 3. */
    SATISFACTORY(3),

    /** A failed exam or credit. */
    FAIL(2),

    /** A passed credit. */
    PASS(0);

    private final int value;

    /**
     * Sets the number for this grade.
     *
     * @param value number for the grade
     */
    Grade(int value) {
        this.value = value;
    }

    /**
     * Gets the number for this grade.
     *
     * @return the number for the grade, or 0 for PASS
     */
    public int getValue() {
        return value;
    }
}
