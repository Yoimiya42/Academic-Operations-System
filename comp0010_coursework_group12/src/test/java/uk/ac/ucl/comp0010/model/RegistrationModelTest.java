package uk.ac.ucl.comp0010.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

// 在 RegistrationModelTest.java

class RegistrationModelTest {

  private Student s1;
  private Student s2_diff; // 给他一个新名字
  private Module m1;
  private Registration reg1;

  @BeforeEach
  void setUp() {
    // 【【 修复 】】: 使用“有参构造函数”来创建带有业务键的Student
    s1 = new Student("Harry", "Potter", "hpotter", "hp@hogwarts.com");
    s2_diff = new Student("Ron", "Weasley", "rweasley", "rw@hogwarts.com");

    m1 = new Module("Potions", "POT101", false);

    reg1 = new Registration(m1, LocalDate.now(), "A");
    reg1.setStudent(s1);
  }

  @Test
  void testEqualsAndHashCodeLogicCoversAllBranches() {
    // 1. (Arrange)
    // reg2_equal: 关键字段(s1, m1)相同
    Registration reg2_equal = new Registration(m1, LocalDate.now(), "B");
    reg2_equal.setStudent(s1);

    // reg3_diff_student: student 不同 (s2_diff)
    Registration reg3_diff_student = new Registration(m1, LocalDate.now(), "A");
    reg3_diff_student.setStudent(s2_diff); // <-- 使用 s2_diff

    // 2. (Assert) 覆盖所有分支
    assertThat(reg1).isEqualTo(reg1);                  // 分支 1 (this == o)
    assertThat(reg1).isNotEqualTo(null);              // 分支 2 (o == null)
    assertThat(reg1).isNotEqualTo(new Object());      // 分支 2 (getClass())

    // 【【 现在这些可以正常工作了 】】
    assertThat(reg1).isEqualTo(reg2_equal);           // 分支 3 (return true)
    assertThat(reg1).isNotEqualTo(reg3_diff_student); // 分支 3 (return false, "hpotter" != "rweasley")

    // 3. (Assert) 覆盖 hashCode
    assertThat(reg1.hashCode()).isEqualTo(reg2_equal.hashCode());
  }

}
