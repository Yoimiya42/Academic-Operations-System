package uk.ac.ucl.comp0010.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Grade;

class GradeCalculatorTest {

  private final GradeCalculator calculator = new GradeCalculator();

  @Test
  void calculateAverage_shouldReturnZero_whenListIsNull() {
    Double result = calculator.calculateAverage(null);
    assertEquals(0.0, result);
  }

  @Test
  void calculateAverage_shouldReturnZero_whenListIsEmpty() {
    Double result = calculator.calculateAverage(Collections.emptyList());
    assertEquals(0.0, result);
  }

  @Test
  void calculateAverage_shouldCalculateCorrectAverage_whenListIsValid() {
    Grade g1 = new Grade(); g1.setScore(80);
    Grade g2 = new Grade(); g2.setScore(90);
    List<Grade> grades = Arrays.asList(g1, g2);

    Double result = calculator.calculateAverage(grades);

    assertEquals(85.0, result);
  }

  @Test
  void calculateAverage_shouldIgnoreNullScores() {
    Grade g1 = new Grade(); g1.setScore(100);
    Grade g2 = new Grade(); g2.setScore(null);
    List<Grade> grades = Arrays.asList(g1, g2);

    Double result = calculator.calculateAverage(grades);

    assertEquals(100.0, result);
  }
}
