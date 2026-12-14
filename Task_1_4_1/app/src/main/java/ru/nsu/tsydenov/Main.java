
package ru.nsu.tsydenov;

import java.time.LocalDate;
import ru.nsu.tsydenov.gradebook.Assessment;
import ru.nsu.tsydenov.gradebook.AssessmentType;
import ru.nsu.tsydenov.gradebook.Grade;
import ru.nsu.tsydenov.gradebook.GradeBook;
import ru.nsu.tsydenov.gradebook.Semester;

/**
 * Shows how the grade book works.
 */
public class Main {
    /**
     * Prints results for two students.
     *
     * @param args values from the command line, unused here
     */
    public static void main(String[] args) {
        try {
            GradeBook paidStudent = new GradeBook(true, 5);

            paidStudent.addSemester(new Semester(1));
            paidStudent.addAssessment(1,
                    new Assessment("Math", AssessmentType.EXAM, Grade.FAIL,
                            LocalDate.of(2026, 1, 15)));
            paidStudent.addAssessment(1,
                    new Assessment("Programming", AssessmentType.EXAM, Grade.EXCELLENT));
            paidStudent.addAssessment(1,
                    new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
            paidStudent.completeSemester(1);
            paidStudent.addRetake(1,
                    new Assessment("Math", AssessmentType.EXAM, Grade.GOOD,
                            LocalDate.of(2026, 2, 5)));

            paidStudent.addSemester(new Semester(2));
            paidStudent.addAssessment(2,
                    new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
            paidStudent.addAssessment(2,
                    new Assessment("Physics", AssessmentType.EXAM, Grade.GOOD));
            paidStudent.addAssessment(2,
                    new Assessment("History", AssessmentType.DIFFERENTIATED_CREDIT,
                            Grade.SATISFACTORY));
            paidStudent.completeSemester(2);

            System.out.println("-----Paid student----");
            System.out.println("Math attempts in semester 1:");
            for (Assessment attempt : paidStudent.getAssessmentHistory(
                    1, "Math", AssessmentType.EXAM)) {
                System.out.println(attempt.getDate() + " " + attempt.getGrade().getDisplayName());
            }
            System.out.println("Average grade: "
                    + paidStudent.calculateAverageGrade());
            System.out.println("Can transfer to budget: "
                    + paidStudent.canTransferToBudget());
            System.out.println("Can get honors diploma: "
                    + paidStudent.canGetHonorsDiploma());
            System.out.println("Can get increased scholarship: "
                    + paidStudent.canGetIncreasedScholarship());

            GradeBook budgetStudent = new GradeBook(false, 4);

            budgetStudent.addSemester(new Semester(1));
            budgetStudent.addAssessment(1,
                    new Assessment("Math", AssessmentType.EXAM, Grade.EXCELLENT));
            budgetStudent.addAssessment(1,
                    new Assessment("Programming", AssessmentType.EXAM, Grade.EXCELLENT));
            budgetStudent.addAssessment(1,
                    new Assessment("English", AssessmentType.CREDIT, Grade.PASS));
            budgetStudent.completeSemester(1);

            budgetStudent.addSemester(new Semester(2));
            budgetStudent.addAssessment(2,
                    new Assessment("Physics", AssessmentType.EXAM, Grade.EXCELLENT));
            budgetStudent.addAssessment(2,
                    new Assessment("Algorithms", AssessmentType.DIFFERENTIATED_CREDIT,
                            Grade.EXCELLENT));
            budgetStudent.completeSemester(2);

            System.out.println("----Budget student----");
            System.out.println("Average grade: "
                    + budgetStudent.calculateAverageGrade());
            System.out.println("Can transfer to budget: "
                    + budgetStudent.canTransferToBudget());
            System.out.println("Can get honors diploma: "
                    + budgetStudent.canGetHonorsDiploma());
            System.out.println("Can get increased scholarship: "
                    + budgetStudent.canGetIncreasedScholarship());

            budgetStudent.setThesisGrade(Grade.GOOD);

            System.out.println();
            System.out.println("----After thesis defense----");
            System.out.println("Thesis grade: GOOD");
            System.out.println("Can get honors diploma: "
                    + budgetStudent.canGetHonorsDiploma());
        } catch(Exception e) {
            System.out.print(e.getMessage());
        }
    }
}
