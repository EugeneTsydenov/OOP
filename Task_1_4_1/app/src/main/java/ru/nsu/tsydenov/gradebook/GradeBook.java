package ru.nsu.tsydenov.gradebook;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A student's grade book.
 */
public class GradeBook {
    private final List<Semester> semesters;
    private final boolean paid;
    private final int totalFinalAssessments;
    private Grade thesisGrade;

    /**
     * Creates an empty grade book.
     *
     * @param paid true if the student pays
     * @param totalFinalAssessments number of final grades in the study plan
     * @throws IllegalArgumentException if the number is below 1
     */
    public GradeBook(boolean paid, int totalFinalAssessments) {
        if (totalFinalAssessments <= 0) {
            throw new IllegalArgumentException(
                    "Total final assessments must be positive");
        }

        this.semesters = new ArrayList<>();
        this.paid = paid;
        this.totalFinalAssessments = totalFinalAssessments;
        this.thesisGrade = null;
    }

    /**
     * Adds a copy of a semester.
     *
     * @param semester semester to copy
     * @throws NullPointerException if the semester is null
     * @throws IllegalArgumentException if the number is already used
     */
    public void addSemester(Semester semester) {
        Objects.requireNonNull(semester);

        for (Semester current : semesters) {
            if (current.getNumber() == semester.getNumber()) {
                throw new IllegalArgumentException("Duplicate semester");
            }
        }

        semesters.add(new Semester(semester));
        semesters.sort(Comparator.comparingInt(Semester::getNumber));
    }

    /**
     * Adds a result to a semester.
     *
     * @param semesterNumber semester number
     * @param assessment result to add
     * @throws IllegalArgumentException if the semester is missing
     * @throws IllegalStateException if the semester is finished
     * @throws NullPointerException if the result is null
     */
    public void addAssessment(int semesterNumber, Assessment assessment) {
        Semester semester = findSemester(semesterNumber);
        semester.addAssessment(assessment);
    }

    /**
     * Records a retake in the semester of the original assessment.
     *
     * @param semesterNumber original semester number
     * @param attempt retake result
     * @throws IllegalArgumentException if the semester or original assessment is missing
     * @throws NullPointerException if the attempt is null
     */
    public void addRetake(int semesterNumber, Assessment attempt) {
        findSemester(semesterNumber).addRetake(attempt);
    }

    /**
     * Gets the dated attempts for an assessment in its original semester.
     *
     * @param semesterNumber original semester number
     * @param subject subject name
     * @param type exam or credit type
     * @return an immutable history in date order
     * @throws IllegalArgumentException if the semester is missing
     */
    public List<Assessment> getAssessmentHistory(
            int semesterNumber, String subject, AssessmentType type) {
        return findSemester(semesterNumber).getAssessmentHistory(subject, type);
    }

    /**
     * Marks a semester as finished.
     *
     * @param semesterNumber semester number
     * @throws IllegalArgumentException if the semester is missing
     */
    public void completeSemester(int semesterNumber) {
        Semester semester = findSemester(semesterNumber);
        semester.complete();
    }

    /**
     * Saves the final project grade.
     *
     * @param grade final project grade
     * @throws NullPointerException if the grade is null
     * @throws IllegalArgumentException if the grade is PASS
     */
    public void setThesisGrade(Grade grade) {
        Objects.requireNonNull(grade);

        if (grade == Grade.PASS) {
            throw new IllegalArgumentException("Invalid thesis grade");
        }

        this.thesisGrade = grade;
    }

    /**
     * Finds the average grade so far.
     *
     * @return the average of passing numeric grades, or 0 if there are none
     */
    public double calculateAverageGrade() {
        int sum = 0;
        int count = 0;

        for (Semester semester : semesters) {
            GradeStats stats = semester.getGradeStats();

            sum += stats.sum();
            count += stats.count();
        }

        return count == 0 ? 0.0 : (double) sum / count;
    }

    /**
     * Checks if a paying student can study for free.
     *
     * @return true if the student pays and the last two finished semesters
     *     have no fails or exam grades of 3
     */
    public boolean canTransferToBudget() {
        if (!paid) {
            return false;
        }

        int completedCount = 0;

        for (int i = semesters.size() - 1;
                i >= 0 && completedCount < 2;
                i--) {

            Semester semester = semesters.get(i);

            if (!semester.isCompleted()) {
                continue;
            }

            if (semester.hasBlockingGradesForTransfer()) {
                return false;
            }

            completedCount++;
        }

        return completedCount == 2;
    }

    /**
     * Checks if the student can still get a diploma with honors.
     *
     * @return true if the student can still meet the grade rules
     * @throws IllegalStateException if there are too many final grades
     */
    public boolean canGetHonorsDiploma() {
        if (thesisGrade != null && thesisGrade != Grade.EXCELLENT) {
            return false;
        }

        Map<String, Grade> finalGrades = new HashMap<>();

        for (Semester semester : semesters) {
            finalGrades.putAll(semester.getFinalGrades());
        }

        if (finalGrades.size() > totalFinalAssessments) {
            throw new IllegalStateException("Too many final assessments");
        }

        int excellentCount = 0;

        for (Grade grade : finalGrades.values()) {
            if (grade == Grade.SATISFACTORY || grade == Grade.FAIL) {
                return false;
            }

            if (grade == Grade.EXCELLENT) {
                excellentCount++;
            }
        }

        int remaining = totalFinalAssessments - finalGrades.size();
        int maxExcellent = excellentCount + remaining;

        return maxExcellent * 4L >= totalFinalAssessments * 3L;
    }

    /**
     * Checks if the student can get a higher scholarship now.
     *
     * @return true if the student studies for free and the last finished
     *     semester meets the grade rules
     */
    public boolean canGetIncreasedScholarship() {
        if (paid) {
            return false;
        }

        for (int i = semesters.size() - 1; i >= 0; i--) {
            Semester semester = semesters.get(i);

            if (semester.isCompleted()) {
                return semester.hasOnlyExcellentGrades();
            }
        }

        return false;
    }

    /**
     * Finds a semester by its number.
     *
     * @param number number to look for
     * @return the semester with this number
     * @throws IllegalArgumentException if the semester is missing
     */
    private Semester findSemester(int number) {
        for (Semester semester : semesters) {
            if (semester.getNumber() == number) {
                return semester;
            }
        }

        throw new IllegalArgumentException("Semester not found: " + number);
    }
}
