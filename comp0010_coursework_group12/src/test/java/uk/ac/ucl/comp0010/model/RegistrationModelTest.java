package uk.ac.ucl.comp0010.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

class RegistrationModelTest {

  private Student s1;
  private Student s2_diff; 
  private Module m1;
  private Registration reg1;

  @BeforeEach
  void setUp() {
    s1 = new Student("Harry", "Potter", "hpotter", "hp@hogwarts.com");
    s2_diff = new Student("Ron", "Weasley", "rweasley", "rw@hogwarts.com");

    m1 = new Module("Potions", "POT101", false);

    reg1 = new Registration(m1, LocalDate.now(), "A");
    reg1.setStudent(s1);
  }

  @Test
  void testEqualsAndHashCodeLogicCoversAllBranches() {
    Registration reg2_equal = new Registration(m1, LocalDate.now(), "B");
    reg2_equal.setStudent(s1);

    Registration reg3_diff_student = new Registration(m1, LocalDate.now(), "A");
    reg3_diff_student.setStudent(s2_diff); // <-- 使用 s2_diff

    assertThat(reg1).isEqualTo(reg1);            
    assertThat(reg1).isNotEqualTo(null);  
    assertThat(reg1).isNotEqualTo(new Object());   

    assertThat(reg1).isEqualTo(reg2_equal);    
    assertThat(reg1).isNotEqualTo(reg3_diff_student); 


    assertThat(reg1.hashCode()).isEqualTo(reg2_equal.hashCode());
  }

}

