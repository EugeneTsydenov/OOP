package ru.nsu.tsydenov.gradebook;

import java.util.ArrayList;
import java.util.Comparator;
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

    private record AssessmentKey(String subject, AssessmentType type) {
    }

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
     * Records another attempt for an existing assessment, even after the semester ends.
     *
     * @param attempt retake result
     * @throws IllegalArgumentException if the semester has no matching assessment
     * @throws NullPointerException if the attempt is null
     */
    public void addRetake(Assessment attempt) {
        Objects.requireNonNull(attempt);

        boolean hasOriginal = assessments.stream()
                .anyMatch(assessment -> matches(assessment, attempt.getSubject(), attempt.getType()));
        if (!hasOriginal) {
            throw new IllegalArgumentException("Assessment not found: " + attempt.getSubject());
        }

        assessments.add(attempt);
    }

    /**
     * Gets all attempts for a subject and assessment type in date order.
     *
     * @param subject subject name
     * @param type exam or credit type
     * @return an immutable history, with same-date attempts in recording order
     */
    public List<Assessment> getAssessmentHistory(String subject, AssessmentType type) {
        return assessments.stream()
                .filter(assessment -> matches(assessment, subject, type))
                .sorted(Comparator.comparing(Assessment::getDate))
                .toList();
    }

    private static boolean matches(Assessment assessment, String subject, AssessmentType type) {
        return assessment.getSubject().equals(subject) && assessment.getType() == type;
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
     * Adds up and counts the latest passing numeric grades.
     *
     * @return the total and count of number grades
     */
    public GradeStats getGradeStats() {
        int sum = 0;
        int count = 0;

        for (Assessment assessment : getEffectiveAssessments().values()) {
            if (assessment.hasNumericGrade() && assessment.getGrade() != Grade.FAIL) {
                sum += assessment.getGrade().getValue();
                count++;
            }
        }

        return new GradeStats(sum, count);
    }

    /**
     * Checks for grades that block the move to free study.
     *
     * @return true if any assessment is unpassed or has a current exam grade of 3
     */
    public boolean hasBlockingGradesForTransfer() {
        for (Assessment assessment : getEffectiveAssessments().values()) {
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

        for (Assessment assessment : getEffectiveAssessments().values()) {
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
     * Gets the latest passing numeric grade for each subject in this semester.
     *
     * @return a map of subject names and their grades, with FAIL for unpassed subjects
     */
    public Map<String, Grade> getFinalGrades() {
        Map<String, Assessment> results = new HashMap<>();

        for (Assessment assessment : assessments) {
            if (assessment.hasNumericGrade()) {
                results.merge(assessment.getSubject(), assessment, Semester::selectResult);
            }
        }

        Map<String, Grade> grades = new HashMap<>();
        results.forEach((subject, assessment) -> grades.put(subject, assessment.getGrade()));
        return grades;
    }

    private Map<AssessmentKey, Assessment> getEffectiveAssessments() {
        Map<AssessmentKey, Assessment> results = new HashMap<>();

        for (Assessment assessment : assessments) {
            AssessmentKey key = new AssessmentKey(assessment.getSubject(), assessment.getType());
            results.merge(key, assessment, Semester::selectResult);
        }

        return results;
    }

    private static Assessment selectResult(Assessment current, Assessment candidate) {
        boolean currentPassed = current.getGrade() != Grade.FAIL;
        boolean candidatePassed = candidate.getGrade() != Grade.FAIL;

        if (currentPassed != candidatePassed) {
            return candidatePassed ? candidate : current;
        }

        return candidate.getDate().isBefore(current.getDate()) ? current : candidate;
    }
}
