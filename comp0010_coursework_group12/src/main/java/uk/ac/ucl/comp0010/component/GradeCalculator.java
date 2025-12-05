package uk.ac.ucl.comp0010.component;

import java.util.List;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.model.Grade;

/**
 * Performs calculation logic for academic grades.
 *
 * <p>This component is responsible for pure mathematical operations on Grade objects,
 *     independent of database interactions.
 *
 * @author Tianyi
 */
@Component
public class GradeCalculator {

  /**
   * Calculates the average score from a list of grades.
   *
   * <p>Grades with null scores are filtered out before calculation.
   *     If the input list is null or empty, the method returns 0.0.
   *
   * @param grades the list of grade objects to process
   * @return the calculated average score, or 0.0 if no valid grades are present
   */
  public Double calculateAverage(List<Grade> grades) {
    if (grades == null || grades.isEmpty()) {
      return 0.0;
    }
    return grades.stream()
        .filter(grade -> grade.getScore() != null)
        .mapToDouble(Grade::getScore)
        .average()
        .orElse(0.0);
  }
}
