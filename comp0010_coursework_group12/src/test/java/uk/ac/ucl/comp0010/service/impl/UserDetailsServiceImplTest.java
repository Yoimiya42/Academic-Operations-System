package uk.ac.ucl.comp0010.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import uk.ac.ucl.comp0010.repository.UserRepository;

class UserDetailsServiceImplTest {
  private UserRepository userRepository;
  private UserDetailsService customUserDetailsService;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    customUserDetailsService = new UserDetailsServiceImpl(userRepository);
  }

  @Test
  void loadUserByUsername_WhenUserExists_ReturnsUserDetailsWithRolePrefix() {

  }

  @Test
  void loadUserByUsername_WhenUserNotExists_ThrowsUsernameNotFoundException() {

  }
}