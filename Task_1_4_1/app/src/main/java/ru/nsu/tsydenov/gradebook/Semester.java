
package ru.nsu.tsydenov.gradebook;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores assessments for one semester.
 */
public class Semester {
    private final int number;
    private final List<Assessment> assessments;
    private boolean completed;

    public Semester(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("Invalid semester number");
        }

        this.number = number;
        this.assessments = new ArrayList<>();
        this.completed = false;
    }

    Semester(Semester other) {
        this.number = other.number;
        this.assessments = new ArrayList<>(other.assessments);
        this.completed = other.completed;
    }

    public void addAssessment(Assessment assessment) {
        if (completed) {
            throw new IllegalStateException("Semester is already completed");
        }

        assessments.add(Objects.requireNonNull(assessment));
    }

    public List<Assessment> getAssessments() {
        return List.copyOf(assessments);
    }

    public int getNumber() {
        return number;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {
        completed = true;
    }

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

    public boolean hasBlockingGradesForTransfer() {
        for (Assessment assessment : assessments) {
            if (assessment.blocksBudgetTransfer()) {
                return true;
            }
        }

        return false;
    }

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
}
