package uk.ac.ucl.comp0010.event;

import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

@Slf4j
@Component
@RepositoryEventHandler(Module.class)
public class TeacherUserSyncHandler {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TeacherUserSyncHandler(UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @HandleAfterCreate
    public void handleModuleCreated(Module module) {
        String teacherUsername = module.getTeacherUsername();
        if (teacherUsername == null || teacherUsername.isBlank()) {
            return;
        }

        // Avoid duplicate user creation
        if (userRepository.existsByUsername(teacherUsername)) {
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
    }
}
