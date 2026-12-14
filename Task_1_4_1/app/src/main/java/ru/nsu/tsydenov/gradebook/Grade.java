
package ru.nsu.tsydenov.gradebook;

/**
 * Grades in the grade book.
 */
public enum Grade {
    /** Grade 5. */
    EXCELLENT(5, "5"),

    /** Grade 4. */
    GOOD(4, "4"),

    /** Grade 3. */
    SATISFACTORY(3, "3"),

    /** A failed exam or credit. */
    FAIL(2, "Не сдал"),

    /** A passed credit. */
    PASS(0, "Зачтено");

    private final int value;
    private final String displayName;

    Grade(int value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    /**
     * Gets the number for this grade.
     *
     * @return the number for the grade, or 0 for PASS
     */
    public int getValue() {
        return value;
    }

    /**
     * Gets the label to show in the grade book.
     *
     * @return the grade label
     */
    public String getDisplayName() {
        return displayName;
    }
}
