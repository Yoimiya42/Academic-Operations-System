package uk.ac.ucl.comp0010.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.User;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class UserRepositoryTest {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void testUserIdIsGeneratedAndPersisted() {
    // User id is null
    User user = new User();
    user.setUsername("testUserForId");
    user.setPassword("password");
    user.setRole(Role.STUDENT);

    assertThat(user.getId()).isNull();

    User savedUser = userRepository.save(user);

    // GenerateValue works if then id is not null
    assertThat(savedUser.getId()).isNotNull();
    assertThat(savedUser.getId()).isGreaterThan(0L);

    assertThat(savedUser.getUsername()).isEqualTo("testUserForId");
  }
}
