package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.gradebook.Assessment;
import ru.nsu.tsydenov.gradebook.AssessmentType;
import ru.nsu.tsydenov.gradebook.Grade;

/**
 * Tests the Assessment class.
 */
class AssessmentTest {

    @Test
    @DisplayName("Test: create assessment with valid values")
    void testValidAssessmentCreation() {
        LocalDate date = LocalDate.of(2026, 1, 15);
        Assessment assessment = new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT, date);

        assertEquals("Math", assessment.getSubject());
        assertEquals(AssessmentType.EXAM, assessment.getType());
        assertEquals(Grade.EXCELLENT, assessment.getGrade());
        assertEquals(date, assessment.getDate());
    }

    @Test
    @DisplayName("Test: a failed attempt is displayed as Не сдал")
    void testFailedAttemptStatus() {
        Assessment assessment = new Assessment("Math", AssessmentType.EXAM, Grade.FAIL);

        assertEquals("Не сдал", assessment.getGrade().getDisplayName());
    }

    @Test
    @DisplayName("Test: blank subject throws exception")
    void testBlankSubjectThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("", AssessmentType.EXAM, Grade.GOOD));
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment(" ", AssessmentType.EXAM, Grade.GOOD));
    }

    @Test
    @DisplayName("Test: null values throw exception")
    void testNullValuesThrowException() {
        assertThrows(NullPointerException.class,
                () -> new Assessment(null, AssessmentType.EXAM, Grade.GOOD));
        assertThrows(NullPointerException.class,
                () -> new Assessment("Math", null, Grade.GOOD));
        assertThrows(NullPointerException.class,
                () -> new Assessment("Math", AssessmentType.EXAM, null));
    }

    @Test
    @DisplayName("Test: a credit cannot have a grade of 4")
    void testInvalidCreditGradeThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("English", AssessmentType.CREDIT, Grade.GOOD));
    }

    @Test
    @DisplayName("Test: exams and graded credits cannot use PASS")
    void testInvalidPassGradeThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("Math", AssessmentType.EXAM, Grade.PASS));
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("Math", AssessmentType.DIFFERENTIATED_CREDIT, Grade.PASS));
    }

    @Test
    @DisplayName("Test: exams and graded credits have number grades")
    void testHasNumericGrade() {
        Assessment exam = new Assessment("Math", AssessmentType.EXAM, Grade.GOOD);
        Assessment gradedCredit = new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.FAIL);
        Assessment credit = new Assessment("English", AssessmentType.CREDIT, Grade.PASS);

        assertTrue(exam.hasNumericGrade());
        assertTrue(gradedCredit.hasNumericGrade());
        assertFalse(credit.hasNumericGrade());
    }

    @Test
    @DisplayName("Test: fail and exam grade of 3 block budget transfer")
    void testBlocksBudgetTransfer() {
        Assessment exam = new Assessment("Math", AssessmentType.EXAM, Grade.SATISFACTORY);
        Assessment gradedCredit = new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY);
        Assessment credit = new Assessment("English", AssessmentType.CREDIT, Grade.FAIL);

        assertTrue(exam.blocksBudgetTransfer());
        assertFalse(gradedCredit.blocksBudgetTransfer());
        assertTrue(credit.blocksBudgetTransfer());
    }

    @Test
    @DisplayName("Test: a higher scholarship needs grades of 5 and passed credits")
    void testBlocksIncreasedScholarship() {
        Assessment excellentExam = new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT);
        Assessment goodExam = new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD);
        assertFalse(excellentExam.blocksIncreasedScholarship());
        assertTrue(goodExam.blocksIncreasedScholarship());

        Assessment passedCredit = new Assessment("English", AssessmentType.CREDIT, Grade.PASS);
        Assessment failedCredit = new Assessment("History", AssessmentType.CREDIT, Grade.FAIL);
        assertFalse(passedCredit.blocksIncreasedScholarship());
        assertTrue(failedCredit.blocksIncreasedScholarship());
    }
}
