
package ru.nsu.tsydenov.gradebook;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Stores student grades and checks academic conditions.
 */
public class GradeBook {
    private final List<Semester> semesters;
    private final boolean paid;
    private final int totalFinalAssessments;
    private Grade thesisGrade;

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

    public void addAssessment(int semesterNumber, Assessment assessment) {
        Semester semester = findSemester(semesterNumber);
        semester.addAssessment(assessment);
    }

    public void completeSemester(int semesterNumber) {
        Semester semester = findSemester(semesterNumber);
        semester.complete();
    }

    public void setThesisGrade(Grade grade) {
        Objects.requireNonNull(grade);

        if (grade == Grade.PASS) {
            throw new IllegalArgumentException("Invalid thesis grade");
        }

        this.thesisGrade = grade;
    }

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

    public boolean canGetHonorsDiploma() {
        if (thesisGrade != null && thesisGrade != Grade.EXCELLENT) {
            return false;
        }

        Map<String, Grade> finalGrades = new HashMap<>();

        for (Semester semester : semesters) {
            for (Assessment assessment : semester.getAssessments()) {
                if (assessment.hasNumericGrade()) {
                    finalGrades.put(
                            assessment.getSubject(),
                            assessment.getGrade()
                    );
                }
            }
        }

        if (finalGrades.size() > totalFinalAssessments) {
            throw new IllegalStateException(
                    "Too many final assessments");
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

    private Semester findSemester(int number) {
        for (Semester semester : semesters) {
            if (semester.getNumber() == number) {
                return semester;
            }
        }

        throw new IllegalArgumentException("Semester not found: " + number);
    }
}
