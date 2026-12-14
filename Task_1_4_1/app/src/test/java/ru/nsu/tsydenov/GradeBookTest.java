package ru.nsu.tsydenov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.tsydenov.gradebook.Assessment;
import ru.nsu.tsydenov.gradebook.AssessmentType;
import ru.nsu.tsydenov.gradebook.Grade;
import ru.nsu.tsydenov.gradebook.GradeBook;
import ru.nsu.tsydenov.gradebook.Semester;

/**
 * Tests the GradeBook class.
 */
class GradeBookTest {

    @Test
    @DisplayName("Test: invalid number of final grades throws exception")
    void testInvalidFinalGradeCountThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(true, 0));
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(true, -1));
    }

    @Test
    @DisplayName("Test: adding the same semester number throws exception")
    void testDuplicateSemesterThrowsException() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));

        assertThrows(IllegalArgumentException.class, () -> gradeBook.addSemester(new Semester(1)));
    }

    @Test
    @DisplayName("Test: missing semester throws exception")
    void testMissingSemesterThrowsException() {
        GradeBook gradeBook = new GradeBook(true, 4);
        Assessment assessment = new Assessment("Math", AssessmentType.EXAM, Grade.GOOD);

        assertThrows(IllegalArgumentException.class, () -> gradeBook.addAssessment(1, assessment));
        assertThrows(IllegalArgumentException.class, () -> gradeBook.completeSemester(1));
    }

    @Test
    @DisplayName("Test: grade book keeps a copy of the semester")
    void testAddSemesterKeepsCopy() {
        Semester semester = new Semester(1);
        semester.addAssessment(new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(semester);
        semester.addAssessment(new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));

        assertEquals(5.0, gradeBook.calculateAverageGrade());
    }

    @Test
    @DisplayName("Test: average is zero with only a pass credit and a failed exam")
    void testAverageWithoutPassingNumericGrades() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.FAIL));

        assertEquals(0.0, gradeBook.calculateAverageGrade());
    }

    @Test
    @DisplayName("Test: average uses number grades from all semesters")
    void testCalculateAverageGrade() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.completeSemester(1);

        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Math", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.addAssessment(2, new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.GOOD));
        gradeBook.addAssessment(2, new Assessment("English", AssessmentType.CREDIT, Grade.PASS));

        assertEquals(13.0 / 3, gradeBook.calculateAverageGrade(), 0.0001);
    }

    @Test
    @DisplayName("Test: a finished semester keeps dated retakes and uses the passing result")
    void testRetakeAfterSemesterCompletion() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        Assessment failedExam = new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 1, 15));
        Assessment failedRetake = new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 1, 29));
        Assessment passedRetake = new Assessment("Math", AssessmentType.EXAM, Grade.GOOD,
                LocalDate.of(2026, 2, 5));
        gradeBook.addAssessment(1, failedExam);
        gradeBook.completeSemester(1);
        gradeBook.addRetake(1, passedRetake);
        gradeBook.addRetake(1, failedRetake);

        assertEquals(List.of(failedExam, failedRetake, passedRetake),
                gradeBook.getAssessmentHistory(1, "Math", AssessmentType.EXAM));
        assertEquals(4.0, gradeBook.calculateAverageGrade());
    }

    @Test
    @DisplayName("Test: budget transfer needs two finished semesters")
    void testTransferNeedsTwoFinishedSemesters() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.completeSemester(1);

        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Physics",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY));
        assertFalse(gradeBook.canTransferToBudget());

        gradeBook.completeSemester(2);
        assertTrue(gradeBook.canTransferToBudget());
    }

    @Test
    @DisplayName("Test: an exam grade of 3 blocks transfer")
    void testExamGradeOfThreeBlocksTransfer() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.completeSemester(1);
        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2,
                new Assessment("Physics", AssessmentType.EXAM, Grade.SATISFACTORY));
        gradeBook.completeSemester(2);

        assertFalse(gradeBook.canTransferToBudget());
    }

    @Test
    @DisplayName("Test: a passed retake clears a failed exam for budget transfer")
    void testPassedRetakeAllowsBudgetTransfer() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.completeSemester(1);
        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Physics", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 6, 15)));
        gradeBook.completeSemester(2);

        assertFalse(gradeBook.canTransferToBudget());

        gradeBook.addRetake(2, new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD,
                LocalDate.of(2026, 6, 29)));

        assertTrue(gradeBook.canTransferToBudget());
    }

    @Test
    @DisplayName("Test: transfer uses only the last two finished semesters")
    void testTransferUsesLastTwoFinishedSemesters() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(3));
        gradeBook.addSemester(new Semester(1));
        gradeBook.addSemester(new Semester(4));
        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(1,
                new Assessment("Math", AssessmentType.EXAM, Grade.SATISFACTORY));
        gradeBook.addAssessment(2, new Assessment("Physics", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.addAssessment(3, new Assessment("History", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.addAssessment(4,
                new Assessment("Biology", AssessmentType.EXAM, Grade.SATISFACTORY));
        gradeBook.completeSemester(1);
        gradeBook.completeSemester(2);
        assertFalse(gradeBook.canTransferToBudget());

        gradeBook.completeSemester(3);

        assertTrue(gradeBook.canTransferToBudget());
    }

    @Test
    @DisplayName("Test: a student who studies for free does not transfer")
    void testBudgetStudentCannotTransfer() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.completeSemester(1);
        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.completeSemester(2);

        assertFalse(gradeBook.canTransferToBudget());
    }

    @Test
    @DisplayName("Test: honors are possible while enough grades can still be 5")
    void testHonorsDiplomaForecast() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.GOOD));

        assertTrue(gradeBook.canGetHonorsDiploma());

        gradeBook.addAssessment(1, new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));
        assertFalse(gradeBook.canGetHonorsDiploma());
    }

    @Test
    @DisplayName("Test: honors use the passed retake and accept 75 percent of grades at 5")
    void testHonorsDiplomaUsesPassedRetake() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1,
                new Assessment("Math", AssessmentType.EXAM, Grade.SATISFACTORY));
        gradeBook.addAssessment(1, new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));
        gradeBook.completeSemester(1);

        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 6, 15)));
        gradeBook.addAssessment(2, new Assessment("History", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.addAssessment(2, new Assessment("Biology", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.addAssessment(2, new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
        gradeBook.completeSemester(2);
        gradeBook.setThesisGrade(Grade.EXCELLENT);

        assertFalse(gradeBook.canGetHonorsDiploma());

        gradeBook.addRetake(2, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT,
                LocalDate.of(2026, 6, 29)));

        assertTrue(gradeBook.canGetHonorsDiploma());
    }

    @Test
    @DisplayName("Test: an exam grade of 3 blocks honors")
    void testExamGradeOfThreeBlocksHonors() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1,
                new Assessment("Math", AssessmentType.EXAM, Grade.SATISFACTORY));

        assertFalse(gradeBook.canGetHonorsDiploma());
    }

    @Test
    @DisplayName("Test: a graded credit with 3 blocks honors")
    void testGradedCreditOfThreeBlocksHonors() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math",
                AssessmentType.DIFFERENTIATED_CREDIT, Grade.SATISFACTORY));

        assertFalse(gradeBook.canGetHonorsDiploma());
    }

    @Test
    @DisplayName("Test: final project grade below 5 blocks honors")
    void testFinalProjectGradeBlocksHonors() {
        GradeBook gradeBook = new GradeBook(false, 1);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.setThesisGrade(Grade.GOOD);

        assertFalse(gradeBook.canGetHonorsDiploma());
    }

    @Test
    @DisplayName("Test: pass as the final project grade throws exception")
    void testPassAsFinalProjectGradeThrowsException() {
        GradeBook gradeBook = new GradeBook(false, 4);

        assertThrows(IllegalArgumentException.class, () -> gradeBook.setThesisGrade(Grade.PASS));
    }

    @Test
    @DisplayName("Test: more final grades than planned throws exception")
    void testTooManyFinalGradesThrowsException() {
        GradeBook gradeBook = new GradeBook(false, 1);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.addAssessment(1, new Assessment("Physics", AssessmentType.EXAM, Grade.EXCELLENT));

        assertThrows(IllegalStateException.class, gradeBook::canGetHonorsDiploma);
    }

    @Test
    @DisplayName("Test: paid student cannot get a higher scholarship")
    void testPaidStudentCannotGetIncreasedScholarship() {
        GradeBook gradeBook = new GradeBook(true, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        gradeBook.completeSemester(1);

        assertFalse(gradeBook.canGetIncreasedScholarship());
    }

    @Test
    @DisplayName("Test: higher scholarship uses the last finished semester")
    void testScholarshipUsesLastFinishedSemester() {
        GradeBook gradeBook = new GradeBook(false, 4);
        gradeBook.addSemester(new Semester(1));
        gradeBook.addAssessment(1, new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
        assertFalse(gradeBook.canGetIncreasedScholarship());

        gradeBook.completeSemester(1);
        gradeBook.addSemester(new Semester(2));
        gradeBook.addAssessment(2, new Assessment("Physics", AssessmentType.EXAM, Grade.FAIL,
                LocalDate.of(2026, 6, 15)));
        assertTrue(gradeBook.canGetIncreasedScholarship());

        gradeBook.completeSemester(2);
        assertFalse(gradeBook.canGetIncreasedScholarship());

        gradeBook.addRetake(2, new Assessment("Physics", AssessmentType.EXAM, Grade.EXCELLENT,
                LocalDate.of(2026, 6, 29)));

        assertTrue(gradeBook.canGetIncreasedScholarship());
    }
}
