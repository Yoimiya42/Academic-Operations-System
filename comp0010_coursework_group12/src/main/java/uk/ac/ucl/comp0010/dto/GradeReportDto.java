package uk.ac.ucl.comp0010.dto;


/**
 * Data Transfer Object representing a calculated grade report.
 *
 * <p>This record encapsulates the result of a grade calculation operation,
 *     including context about whether it is a student or module report.
 *
 * @param studentId the unique identifier of the student (nullable if module report)
 * @param moduleCode the unique code of the module (nullable if student report)
 * @param type the type of report (e.g., "STUDENT" or "MODULE")
 * @param averageGrade the calculated average score
 * @param message a status message or description of the operation result
 *
 * @author Tianyi
 */
public record GradeReportDto(
    Long studentId,
    String moduleCode,
    String type,
    Double averageGrade,
    String message
) {}
