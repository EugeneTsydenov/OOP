package ru.nsu.tsydenov.gradebook;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A dated attempt for one subject.
 */
public class Assessment {
    private final String subject;
    private final AssessmentType type;
    private final Grade grade;
    private final LocalDate date;

    /**
     * Creates a result for a subject with today's date.
     *
     * @param subject subject name
     * @param type exam or credit type
     * @param grade subject grade
     * @throws NullPointerException if any value is null
     * @throws IllegalArgumentException if the name is blank or the grade does not fit
     */
    public Assessment(String subject, AssessmentType type, Grade grade) {
        this(subject, type, grade, LocalDate.now());
    }

    /**
     * Creates a result for a subject on the given date.
     *
     * @param subject subject name
     * @param type exam or credit type
     * @param grade subject grade
     * @param date attempt date
     * @throws NullPointerException if any value is null
     * @throws IllegalArgumentException if the name is blank or the grade does not fit
     */
    public Assessment(String subject, AssessmentType type, Grade grade, LocalDate date) {
        Objects.requireNonNull(subject);
        Objects.requireNonNull(type);
        Objects.requireNonNull(grade);

        if (subject.isBlank()) {
            throw new IllegalArgumentException("Subject must not be blank");
        }

        if (type == AssessmentType.CREDIT) {
            if (grade != Grade.PASS && grade != Grade.FAIL) {
                throw new IllegalArgumentException("Invalid credit grade");
            }
        } else if (grade == Grade.PASS) {
            throw new IllegalArgumentException("Invalid numeric grade");
        }

        this.subject = subject;
        this.type = type;
        this.grade = grade;
        this.date = Objects.requireNonNull(date);
    }

    /**
     * Gets the subject name.
     *
     * @return the subject name
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Gets the type of exam or credit.
     *
     * @return the type
     */
    public AssessmentType getType() {
        return type;
    }

    /**
     * Gets the grade.
     *
     * @return the grade
     */
    public Grade getGrade() {
        return grade;
    }

    /**
     * Gets the date of the attempt.
     *
     * @return the attempt date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Checks if the grade uses a number.
     *
     * @return true for an exam or a credit with a grade
     */
    public boolean hasNumericGrade() {
        return type == AssessmentType.EXAM
                || type == AssessmentType.DIFFERENTIATED_CREDIT;
    }

    /**
     * Checks if this grade blocks the move to free study.
     *
     * @return true for a fail or an exam grade of 3
     */
    public boolean blocksBudgetTransfer() {
        if (grade == Grade.FAIL) {
            return true;
        }

        return type == AssessmentType.EXAM
                && grade == Grade.SATISFACTORY;
    }

    /**
     * Checks if this grade blocks a higher scholarship.
     *
     * @return true for a fail or a number grade below 5
     */
    public boolean blocksIncreasedScholarship() {
        if (type == AssessmentType.CREDIT) {
            return grade != Grade.PASS;
        }

        return grade != Grade.EXCELLENT;
    }
}
