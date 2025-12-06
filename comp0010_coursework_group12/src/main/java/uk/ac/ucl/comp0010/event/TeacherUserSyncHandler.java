package uk.ac.ucl.comp0010.event;

import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.repository.UserRepository;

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
        
    }
}
