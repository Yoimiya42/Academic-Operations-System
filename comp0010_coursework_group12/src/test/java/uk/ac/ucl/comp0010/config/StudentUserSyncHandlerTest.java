package uk.ac.ucl.comp0010.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentUserSyncHandlerTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private StudentUserSyncHandler handler;

  @Test
  void createStudentAccount_Success() {
    String username = "testStudent";
    Student student = new Student();
    student.setUserName(username);

    when(userRepository.existsByUsername(username)).thenReturn(false);
    when(passwordEncoder.encode("password")).thenReturn("encodedPassword123");

    when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
      User user = invocation.getArgument(0);
      return user;
    });

    handler.createStudentAccount(student);

    verify(passwordEncoder).encode("password");

    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());

    User capturedUser = userCaptor.getValue();
    assertEquals(username, capturedUser.getUsername());
    assertEquals("encodedPassword123", capturedUser.getPassword());
    assertEquals(Role.STUDENT, capturedUser.getRole());

    assertEquals(capturedUser, student.getUser());
  }

  @Test
  void createStudentAccount_NullUsername_ThrowsException() {
    Student student = new Student();
    student.setUserName(null);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      handler.createStudentAccount(student);
    });

    assertEquals("Username cannot be empty", exception.getMessage());

    verifyNoInteractions(userRepository);
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void createStudentAccount_EmptyUsername_ThrowsException() {
    Student student = new Student();
    student.setUserName("");

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      handler.createStudentAccount(student);
    });

    assertEquals("Username cannot be empty", exception.getMessage());
    verifyNoInteractions(userRepository);
  }


  @Test
  void createStudentAccount_UserAlreadyExists_ThrowsException() {
    String username = "existingUser";
    Student student = new Student();
    student.setUserName(username);

    when(userRepository.existsByUsername(username)).thenReturn(true);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      handler.createStudentAccount(student);
    });

    assertEquals("User account already exists for: " + username, exception.getMessage());

    verify(userRepository, times(1)).existsByUsername(username);
    verify(userRepository, never()).save(any());
  }
}
