package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.gradebook.Assessment;
import ru.nsu.tsydenov.gradebook.AssessmentType;
import ru.nsu.tsydenov.gradebook.Grade;
import ru.nsu.tsydenov.gradebook.GradeStats;
import ru.nsu.tsydenov.gradebook.Semester;

/**
 * Tests the Semester class.
 */
class SemesterTest {

    @Test
    @DisplayName("Test: new semester is empty and open")
    void testValidSemesterCreation() {
        Semester semester = new Semester(1);

        assertEquals(1, semester.getNumber());
        assertTrue(semester.getAssessments().isEmpty());
        assertFalse(semester.isCompleted());
        assertEquals(new GradeStats(0, 0), semester.getGradeStats());
    }

    @Test
    @DisplayName("Test: invalid semester number throws exception")
    void testInvalidSemesterNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Semester(0));
        assertThrows(IllegalArgumentException.class, () -> new Semester(-1));
    }

    @Test
    @DisplayName("Test: added result is in the list")
    void testAddAssessment() {
        Semester semester = new Semester(1);
        Assessment assessment = new Assessment("Math", AssessmentType.EXAM, Grade.GOOD);
        semester.addAssessment(assessment);

        assertEquals(List.of(assessment), semester.getAssessments());
    }

    @Test
    @DisplayName("Test: result list cannot be changed")
    void testAssessmentListCannotBeChanged() {
        Semester semester = new Semester(1);
        Assessment assessment = new Assessment("Math", AssessmentType.EXAM, Grade.GOOD);

        assertThrows(UnsupportedOperationException.class,
                () -> semester.getAssessments().add(assessment));
    }

    @Test
    @DisplayName("Test: null result throws exception")
    void testNullAssessmentThrowsException() {
        Semester semester = new Semester(1);

        assertThrows(NullPointerException.class, () -> semester.addAssessment(null));
    }

    @Test
    @DisplayName("Test: finished semester does not accept new assessments")
    void testCompleteSemester() {
        Semester semester = new Semester(1);
        semester.complete();

        assertTrue(semester.isCompleted());
        assertThrows(IllegalStateException.class, () -> semester.addAssessment(
                new Assessment("Math", AssessmentType.EXAM, Grade.GOOD)));
    }

    @Test
    @DisplayName("Test: grade stats count only passed exams and graded credits")
    void testGetGradeStats() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        semester.addAssessment(new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.GOOD));
        semester.addAssessment(new Assessment("English", AssessmentType.CREDIT, Grade.FAIL));
        semester.addAssessment(new Assessment("History", AssessmentType.EXAM, Grade.FAIL));

        assertEquals(new GradeStats(9, 2), semester.getGradeStats());
    }

    @Test
    @DisplayName("Test: an exam grade of 3 blocks budget transfer")
    void testHasBlockingGradesForTransfer() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY));
        assertFalse(semester.hasBlockingGradesForTransfer());

        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.SATISFACTORY));
        assertTrue(semester.hasBlockingGradesForTransfer());
    }

    @Test
    @DisplayName("Test: semester needs at least one 5 and no lower grades")
    void testHasOnlyExcellentGrades() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
        assertFalse(semester.hasOnlyExcellentGrades());

        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        assertTrue(semester.hasOnlyExcellentGrades());

        semester.addAssessment(new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));
        assertFalse(semester.hasOnlyExcellentGrades());
    }

    @Test
    @DisplayName("Test: empty semester has no final grades")
    void testFinalGradesInEmptySemester() {
        Semester semester = new Semester(1);

        assertTrue(semester.getFinalGrades().isEmpty());
    }

    @Test
    @DisplayName("Test: final grades include only exams and graded credits")
    void testFinalGradesSkipPassOrFailCredits() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        semester.addAssessment(new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.GOOD));
        semester.addAssessment(new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
        semester.addAssessment(new Assessment("History", AssessmentType.CREDIT, Grade.FAIL));

        assertEquals(Map.of("Math", Grade.EXCELLENT, "Physics", Grade.GOOD),
                semester.getFinalGrades());
    }

    @Test
    @DisplayName("Test: final grades use the latest passing grade by date")
    void testFinalGradesUseLatestPassingGrade() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 1, 15)));
        semester.addRetake(new Assessment("Math", AssessmentType.EXAM, Grade.GOOD,
                LocalDate.of(2026, 2, 5)));
        semester.addRetake(new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT,
                LocalDate.of(2026, 1, 29)));
        semester.addRetake(new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 2, 12)));
        semester.addAssessment(new Assessment("Math", AssessmentType.CREDIT, Grade.PASS));

        assertEquals(Map.of("Math", Grade.GOOD), semester.getFinalGrades());
        assertEquals(new GradeStats(4, 1), semester.getGradeStats());
    }
}
