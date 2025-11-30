package uk.ac.ucl.comp0010.service.impl;

import java.util.Collections;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import uk.ac.ucl.comp0010.model.User;
import uk.ac.ucl.comp0010.repository.UserRepository;

/**
 * Loads user details from the database for Spring Security authentication.
 *
 * @author Fangming Luan
 */

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

  private final UserRepository userRepository;

  public UserDetailsServiceImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException(username));

    SimpleGrantedAuthority authority =
        new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(), user.getPassword(), Collections.singleton(authority));
  }
}
