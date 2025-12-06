package uk.ac.ucl.comp0010.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.ucl.comp0010.event.TeacherUserSyncHandler;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.repository.UserRepository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TeacherUserSyncHandlerTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private TeacherUserSyncHandler teacherUserSyncHandler;

  // Simulate the encoded password
  private static final String ENCODED_PASSWORD = "encodedPassword123";

  @BeforeEach
  void setUp() {
    when(passwordEncoder.encode(anyString())).thenReturn(ENCODED_PASSWORD);
  }

  @Test
  void handleModuleCreated_ShouldCreateNewTeacherUser() {

    String moduleCode = "COMP0010";
    String teacherUsername = "ucl_teacher";
    Module module = new Module();
    module.setCode(moduleCode);
    module.setTeacherUsername(teacherUsername);

    when(userRepository.existsByUsername(teacherUsername)).thenReturn(false);

    teacherUserSyncHandler.handleModuleCreated(module);

    verify(userRepository, times(1)).existsByUsername(teacherUsername);

    String expectedRawPassword = "teach-" + moduleCode;
    verify(passwordEncoder, times(1)).encode(expectedRawPassword);

    verify(userRepository, times(1)).save(argThat(user ->
        user.getUsername().equals(teacherUsername) &&
            user.getPassword().equals(ENCODED_PASSWORD) &&
            user.getRole().equals(Role.TEACHER)
    ));
  }

  @Test
  void handleModuleCreated_ShouldReturnWhenTeacherUsernameIsNull() {
    Module module = new Module();
    module.setTeacherUsername(null);

    teacherUserSyncHandler.handleModuleCreated(module);

    verifyNoInteractions(userRepository);
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void handleModuleCreated_ShouldReturnWhenTeacherUsernameIsBlank() {

    Module module = new Module();
    module.setTeacherUsername("   "); // 空白字符串

    teacherUserSyncHandler.handleModuleCreated(module);

    verifyNoInteractions(userRepository);
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void handleModuleCreated_ShouldReturnWhenTeacherUserAlreadyExists() {
    String teacherUsername = "existing_teacher";
    Module module = new Module();
    module.setTeacherUsername(teacherUsername);

    when(userRepository.existsByUsername(teacherUsername)).thenReturn(true);

    teacherUserSyncHandler.handleModuleCreated(module);

    verify(userRepository, times(1)).existsByUsername(teacherUsername);

    verify(userRepository, never()).save(any(User.class));

    verify(passwordEncoder, never()).encode(anyString());
  }
}