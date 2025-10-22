package uk.ac.ucl.comp0010.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ModuleModelTest {

  @Test
  void testEqualsAndHashCodeLogicCoversAllBranches() {
    Module m1 = new Module("Software Engineering", "COMP0010", false);
    Module m2_same = new Module("SWE", "COMP0010", true); // 名字不同，但code相同

    Module m3_diff = new Module("Algebra", "MATH0014", false);

    assertThat(m1).isEqualTo(m1);

    assertThat(m1).isNotEqualTo(null);
    assertThat(m1).isNotEqualTo(new Object());

    assertThat(m1).isEqualTo(m2_same);
    assertThat(m1).isNotEqualTo(m3_diff);

    assertThat(m1.hashCode()).isEqualTo(m2_same.hashCode());
  }

  @Test
  void testToStringCoversAllLines() {
    Module m1 = new Module("Software Engineering", "COMP0010", false);

    assertThat(m1.toString())
        .contains("Module{")
        .contains("code='COMP0010'")
        .contains("name='Software Engineering'");
  }
}