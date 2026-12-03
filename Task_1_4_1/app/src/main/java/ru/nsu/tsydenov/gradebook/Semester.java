package ru.nsu.tsydenov.gradebook;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Results for one semester.
 */
public class Semester {
    private final int number;
    private final List<Assessment> assessments;
    private boolean completed;

    /**
     * Creates an empty semester.
     *
     * @param number semester number, starting at 1
     * @throws IllegalArgumentException if the number is less than 1
     */
    public Semester(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("Invalid semester number");
        }

        this.number = number;
        this.assessments = new ArrayList<>();
        this.completed = false;
    }

    /**
     * Copies a semester.
     *
     * @param other semester to copy
     * @throws NullPointerException if the semester is null
     */
    Semester(Semester other) {
        this.number = other.number;
        this.assessments = new ArrayList<>(other.assessments);
        this.completed = other.completed;
    }

    /**
     * Adds a result to this semester.
     *
     * @param assessment result to add
     * @throws IllegalStateException if the semester is finished
     * @throws NullPointerException if the result is null
     */
    public void addAssessment(Assessment assessment) {
        if (completed) {
            throw new IllegalStateException("Semester is already completed");
        }

        assessments.add(Objects.requireNonNull(assessment));
    }

    /**
     * Gets a copy of the result list.
     *
     * @return a list of results that cannot be changed
     */
    public List<Assessment> getAssessments() {
        return List.copyOf(assessments);
    }

    /**
     * Gets the semester number.
     *
     * @return the semester number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Checks if this semester is finished.
     *
     * @return true if the semester is finished
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Marks the semester as finished.
     */
    public void complete() {
        completed = true;
    }

    /**
     * Adds up and counts number grades.
     *
     * @return the total and count of number grades
     */
    public GradeStats getGradeStats() {
        int sum = 0;
        int count = 0;

        for (Assessment assessment : assessments) {
            if (assessment.hasNumericGrade()) {
                sum += assessment.getGrade().getValue();
                count++;
            }
        }

        return new GradeStats(sum, count);
    }

    /**
     * Checks for grades that block the move to free study.
     *
     * @return true if any result is a fail or an exam grade of 3
     */
    public boolean hasBlockingGradesForTransfer() {
        for (Assessment assessment : assessments) {
            if (assessment.blocksBudgetTransfer()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Checks if the grades are all 5 and all credits are passed.
     *
     * @return true if there is at least one 5 and every result is 5 or PASS
     */
    public boolean hasOnlyExcellentGrades() {
        boolean hasNumericGrade = false;

        for (Assessment assessment : assessments) {
            if (assessment.blocksIncreasedScholarship()) {
                return false;
            }

            if (assessment.hasNumericGrade()) {
                hasNumericGrade = true;
            }
        }

        return hasNumericGrade;
    }

    /**
     * Gets the latest numeric grade for each subject in this semester.
     *
     * @return a map of subject names and their grades
     */
    public Map<String, Grade> getFinalGrades() {
        Map<String, Grade> grades = new HashMap<>();

        for (Assessment assessment : assessments) {
            if (assessment.hasNumericGrade()) {
                grades.put(
                        assessment.getSubject(),
                        assessment.getGrade()
                );
            }
        }

        return grades;
    }
}
