
package ru.nsu.tsydenov.gradebook;

import java.util.Objects;

/**
 * Stores a subject and its assessment result.
 */
public class Assessment {
    private final String subject;
    private final AssessmentType type;
    private final Grade grade;

    public Assessment(String subject, AssessmentType type, Grade grade) {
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
    }

    public String getSubject() {
        return subject;
    }

    public AssessmentType getType() {
        return type;
    }

    public Grade getGrade() {
        return grade;
    }

    public boolean hasNumericGrade() {
        return type == AssessmentType.EXAM
                || type == AssessmentType.DIFFERENTIATED_CREDIT;
    }

    public boolean blocksBudgetTransfer() {
        if (grade == Grade.FAIL) {
            return true;
        }

        return type == AssessmentType.EXAM
                && grade == Grade.SATISFACTORY;
    }

    public boolean blocksIncreasedScholarship() {
        if (type == AssessmentType.CREDIT) {
            return grade != Grade.PASS;
        }

        return grade != Grade.EXCELLENT;
    }
}
