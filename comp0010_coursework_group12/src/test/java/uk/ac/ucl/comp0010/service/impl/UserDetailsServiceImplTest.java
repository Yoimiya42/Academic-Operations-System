package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import uk.ac.ucl.comp0010.enums.Role;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

/**
 * Test class for {@link UserDetailsServiceImpl}
 *
 * @author Fangming Luan
 */
class UserDetailsServiceImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private UserDetailsService userDetailsService;

  @BeforeEach
  void setUp() {

  }

  @Test
  void loadUserByUsername_WhenUserExists_ReturnsUserDetailsWithRolePrefix() {
    User user = new User();
    user.setUsername("username");
    user.setPassword("encryptedPwd");
    user.setRole(Role.STUDENT);

    when(userRepository.findByUsername("alice"))
        .thenReturn(Optional.of(user));

    UserDetails details = userDetailsService.loadUserByUsername("username");

    assertEquals("username", details.getUsername());
    assertEquals("encryptedPwd", details.getPassword());
    assertTrue(
        details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"))
    );

    verify(userRepository, times(1)).findByUsername("alice");
  }

  @Test
  void loadUserByUsername_WhenUserNotExists_ThrowsUsernameNotFoundException() {
    when(userRepository.findByUsername("bob"))
        .thenReturn(Optional.empty());

    assertThrows(
        UsernameNotFoundException.class,
        () -> userDetailsService.loadUserByUsername("bob")
    );

    verify(userRepository, times(1)).findByUsername("bob");
  }
}