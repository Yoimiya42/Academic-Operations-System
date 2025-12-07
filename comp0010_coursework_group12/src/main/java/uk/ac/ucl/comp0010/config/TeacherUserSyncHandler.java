package uk.ac.ucl.comp0010.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

/**
 * Synchronizes the creation of a {@link Module} with the creation
 * of a corresponding {@link User} for the teacher assigned to that module.
 *
 * <p>This component is a {@link RepositoryEventHandler}
 * that listens for events on the {@link Module} repository.</p>
 *
 * <p>When a new Module is created (via {@link HandleAfterCreate}),
 * it checks if a User with the specified teacher username already exists. If not, it creates a new
 * User with the TEACHER role and assigns a predictable,
 * temporary default password.</p>
 *
 * @author Fangming Luan
 */
@Slf4j
@Component
@RepositoryEventHandler(Module.class)
public class TeacherUserSyncHandler {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Constructs the handler, injecting the required repositories and utility components.
   *
   * @param userRepository The repository for managing User entities.
   * @param passwordEncoder The encoder used to hash user passwords.
   */
  public TeacherUserSyncHandler(UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Handles the event that occurs immediately after a
   * new {@link Module} entity has been successfully
   * persisted (created).
   *
   * <p>It attempts to create a corresponding {@link User}
   * for the teacher associated with the module,
   * provided the teacher's username is present and
   * a user with that username does not yet exist.</p>
   *
   * <p>A default password is generated in the format
   * {@code "teach-" + module.getCode()}, which is
   * then hashed and stored.</p>
   *
   * @param module The newly created Module entity.
   */
  @HandleAfterCreate
  public void handleModuleCreated(Module module) {
    String teacherUsername = module.getTeacherUsername();
    if (teacherUsername == null || teacherUsername.isBlank()) {
      System.out.println("Teacher creation aborted due to blank teacherUserName");
      return;
    }

    // Avoid duplicate user creation
    if (userRepository.existsByUsername(teacherUsername)) {
      System.out.println("Teacher creation aborted due to duplicate teacherUserName");
      return;
    }

    // predictable default password
    String rawPassword = "teach-" + module.getCode();

    User user = new User();
    user.setUsername(teacherUsername);
    user.setPassword(passwordEncoder.encode(rawPassword));
    user.setRole(Role.TEACHER);

    userRepository.save(user);

    log.info(">>> [EVENT] Teacher user created: " + teacherUsername);
    log.info(">>> Default password: " + rawPassword);
    System.out.println("Auto-created User account for Teacher: "
        + teacherUsername + " with pw "
        + rawPassword);
  }
}
