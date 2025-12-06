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
  private TeacherUserSyncHandler moduleEntityListener;

  // Simulate the encoded password
  private static final String ENCODED_PASSWORD = "encodedPassword123";

  @BeforeEach
  void setUp() {
    when(passwordEncoder.encode(anyString())).thenReturn(ENCODED_PASSWORD);
  }
}