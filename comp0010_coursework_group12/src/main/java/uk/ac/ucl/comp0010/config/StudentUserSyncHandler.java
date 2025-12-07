package uk.ac.ucl.comp0010.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.core.annotation.HandleBeforeCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

/**
 * A Spring Data REST event handler that intercepts operations on {@link Student} entities.
 * This handler ensures that a corresponding {@link User} account is automatically created
 *     and linked whenever a new Student is created via the REST API.
 *
 * @author Tianyi
 */
@Slf4j
@Component
@RepositoryEventHandler(Student.class)
public class StudentUserSyncHandler {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  /**
   * Intercepts the creation of a {@link Student} entity to automatically generate
   *     and link a corresponding {@link User} account.
   * This method executes before the Student is saved to the database. It performs the following:
   * <ul>
   * <li>Validates that the provided username is not empty.</li>
   * <li>Checks if the username already exists in the system.</li>
   * <li>Creates a new {@link User} with the {@link Role#STUDENT} role
   *     and a default encrypted password.</li>
   * <li>Associates the newly created User with the Student entity.</li>
   * </ul>
   *
   * @param student the student entity being created (state before persistence).
   * @throws IllegalArgumentException if the username is null, empty, or already exists.
   */
  @HandleBeforeCreate
  @Transactional
  public void createStudentAccount(Student student) {
    String username = student.getUserName();

    if (username == null || username.isEmpty()) {
      throw new IllegalArgumentException("Username cannot be empty");
    }

    if (userRepository.existsByUsername(username)) {
      throw new IllegalArgumentException("User account already exists for: " + username);
    }

    User newUser = new User();
    newUser.setUsername(username);

    // This is a default password
    newUser.setPassword(passwordEncoder.encode("password"));
    newUser.setRole(Role.STUDENT);

    User savedUser = userRepository.save(newUser);

    student.setUser(savedUser);

    log.info(">>> [EVENT] Student user created: " + username);
    log.info(">>> Default password: " + "password");
    System.out.println("Auto-created User account for Student: " + username);
  }
}