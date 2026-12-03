package ru.nsu.tsydenov.gradebook;

/**
 * The total and count of number grades.
 *
 * @param sum total of the grades
 * @param count number of grades
 */
public record GradeStats(int sum, int count) {
}
