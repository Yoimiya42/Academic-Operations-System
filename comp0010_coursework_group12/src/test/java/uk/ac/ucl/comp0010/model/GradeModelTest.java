package uk.ac.ucl.comp0010.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GradeModelTest {

  private Student s1;
  private Student s2_diff;
  private Module m1;
  private Module m2_diff;
  private Grade grade1;

  @BeforeEach
  void setUp() {
    s1 = new Student("James", "Wang", "JamesW", "jw@outlook.com");
    s2_diff = new Student("Peter", "Zhang", "PeterZ", "pz@outlook.com");

    m1 = new Module("SWE", "COMP0010", false);
    m2_diff = new Module("Algebra3", "MATH0014", false);

    grade1 = new Grade(90, m1);
    grade1.setStudent(s1);
  }

  @Test
  void testEqualsAndHashCodeLogicCoversAllBranches() {

    Grade grade2_equal = new Grade(80, m1);
    grade2_equal.setStudent(s1);

    Grade grade3_diff_student = new Grade(90, m1);
    grade3_diff_student.setStudent(s2_diff);

    Grade grade4_diff_module = new Grade(90, m2_diff);
    grade4_diff_module.setStudent(s1);

    assertThat(grade1).isEqualTo(grade1);
    assertThat(grade1).isNotEqualTo(null);
    assertThat(grade1).isNotEqualTo(new Object());
    assertThat(grade1).isEqualTo(grade2_equal);
    assertThat(grade1).isNotEqualTo(grade3_diff_student);
    assertThat(grade1).isNotEqualTo(grade4_diff_module);

    assertThat(grade1.hashCode()).isEqualTo(grade2_equal.hashCode());
  }

}