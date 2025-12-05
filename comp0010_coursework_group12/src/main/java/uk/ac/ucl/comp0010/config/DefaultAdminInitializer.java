package uk.ac.ucl.comp0010.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

/**
 *
 * Automatically creates a default admin user
 * when application startups and no admin exists.
 *
 * @author Fangming Luan
 */
@Slf4j
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${app.admin.username}")
  private String adminUsername;

  @Value("${app.admin.password}")
  private String adminPassword;

  public DefaultAdminInitializer(UserRepository userRepository,
      PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) throws Exception {
    if (userRepository.findByUsername(adminUsername).isEmpty()) {

      User adminUser = new User();
      adminUser.setUsername(adminUsername);
      adminUser.setPassword(passwordEncoder.encode(adminPassword));
      adminUser.setRole(Role.ADMIN);

      userRepository.save(adminUser);

      log.info("Initial Administrator User created successfully: {}",
          adminUsername);
    } else {
      log.debug("Admin user already exists. "
          + "Skipping initialization for user: {}", adminUsername);
    }
  }
}
