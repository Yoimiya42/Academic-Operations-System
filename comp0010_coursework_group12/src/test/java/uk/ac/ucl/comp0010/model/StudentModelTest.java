package uk.ac.ucl.comp0010.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class StudentModelTest {

  @Test
  void testToStringCoversAllLines() {
    Student s1 = new Student("James", "Wang", "JamesW", "jw@outlook.com");

    assertThat(s1.toString())
        .contains("Student{")
        .contains("username='JamesW'");
  }

  @Test
  void testEqualsAndHashCodeLogicCoversAllBranches() {
    Student s1 = new Student("James", "Wang", "JamesW", "jw@outlook.com");
    Student s2_same = new Student("Mr J", "Wang", "JamesW", "jw@outlook.com");

    Student s3_diff = new Student("Peter", "Zhang", "PeterZ", "pz@outlook.com");

    assertThat(s1).isEqualTo(s1);

    assertThat(s1).isNotEqualTo(null);
    assertThat(s1).isNotEqualTo(new Object());

    assertThat(s1).isEqualTo(s2_same);
    assertThat(s1).isNotEqualTo(s3_diff);

    assertThat(s1.hashCode()).isEqualTo(s2_same.hashCode());
  }

}